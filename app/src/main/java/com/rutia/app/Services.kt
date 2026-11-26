package com.rutia.app

import android.graphics.Bitmap
import android.text.Html
import android.util.Base64
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Secrets {
    // Mantiene compatibilidad con tu llave actual de local.properties / BuildConfig
    val GEMINI_API_KEY: String
        get() = BuildConfig.GEMINI_API_KEY

    val MODELS = listOf(
        "gemini-3.8-flash",
        "gemini-3.8-flash-lite",
        "gemini-3.7-flash",
        "gemini-3.6-flash",
        "gemini-3.5-flash",
        "gemini-3.5-flash-lite",
        "gemini-3-flash-preview",
        "gemini-3.1-flash-lite",
        "gemini-3.1-flash-lite-preview",
        "gemini-2.5-flash",
        "gemini-2.5-flash-lite",
        "gemini-2.5-pro"
    )
}

/** Cliente de Gemini (REST) con matriz de respaldo inspirada en Nahui */
object Gemini {
    suspend fun ask(prompt: String, image: Bitmap? = null): String = withContext(Dispatchers.IO) {
        val apiKey = Secrets.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey.startsWith("PEGA")) {
            return@withContext "⚠️ Falta tu GEMINI_API_KEY en el archivo local.properties"
        }

        val parts = JSONArray().put(JSONObject().put("text", prompt))
        if (image != null) {
            val out = ByteArrayOutputStream()
            image.compress(Bitmap.CompressFormat.JPEG, 80, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            parts.put(
                JSONObject().put(
                    "inline_data",
                    JSONObject().put("mime_type", "image/jpeg").put("data", b64)
                )
            )
        }
        val body = JSONObject().put(
            "contents",
            JSONArray().put(JSONObject().put("parts", parts))
        )

        var firstError: String? = null

        for (model in Secrets.MODELS) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 15000
                    readTimeout = 45000
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("x-goog-api-key", apiKey)
                }

                conn.outputStream.use { it.write(body.toString().toByteArray()) }

                val code = conn.responseCode
                val rawText = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    .bufferedReader()
                    .use { it.readText() }
                conn.disconnect()

                if (code in 200..299) {
                    val parsed = JSONObject(rawText)
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                    if (parsed.isNotBlank()) return@withContext parsed
                } else if (firstError == null) {
                    firstError = "Error de Gemini ($code) con $model: $rawText"
                }
            } catch (e: Exception) {
                if (firstError == null) {
                    firstError = "Fallo de conexión con $model: ${e.message}"
                }
            }
        }

        firstError ?: "No se pudo conectar con la IA."
    }
}

data class RouteInfo(val points: List<LatLng>, val summary: String, val steps: String)

/** Ruta a pie con Google Directions API (usa MAPS_API_KEY). Activa "Directions API" en Google Cloud. */
object Directions {
    suspend fun walking(origin: LatLng, dest: String): RouteInfo? = withContext(Dispatchers.IO) {
        try {
            val fullDest = if (
                dest.contains("villahermosa", ignoreCase = true) ||
                dest.contains("tabasco", ignoreCase = true)
            ) dest else "$dest, Villahermosa, Tabasco"

            val body = JSONObject()
                .put(
                    "origin",
                    JSONObject().put(
                        "location",
                        JSONObject().put(
                            "latLng",
                            JSONObject()
                                .put("latitude", origin.latitude)
                                .put("longitude", origin.longitude)
                        )
                    )
                )
                .put("destination", JSONObject().put("address", fullDest))
                .put("travelMode", "WALK")
                .put("languageCode", "es-MX")

            val url = URL("https://routes.googleapis.com/directions/v2:computeRoutes")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Key", BuildConfig.MAPS_API_KEY)
                setRequestProperty(
                    "X-Goog-FieldMask",
                    "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline,routes.legs.steps.navigationInstruction.instructions"
                )
            }

            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
                .bufferedReader()
                .use { it.readText() }
            conn.disconnect()

            if (code !in 200..299) {
                android.util.Log.e("UbimexRoutes", "HTTP $code: $raw")
                return@withContext null
            }

            val routes = JSONObject(raw).optJSONArray("routes")
            if (routes == null || routes.length() == 0) return@withContext null

            val route = routes.getJSONObject(0)
            val encodedPolyline = route
                .optJSONObject("polyline")
                ?.optString("encodedPolyline")
                .orEmpty()
            if (encodedPolyline.isBlank()) return@withContext null

            val meters = route.optInt("distanceMeters", 0)
            val distText = if (meters >= 1000) {
                String.format(java.util.Locale.US, "%.1f km", meters / 1000.0)
            } else {
                "$meters m"
            }

            val durationRaw = route.optString("duration", "0s").removeSuffix("s")
            val seconds = durationRaw.toDoubleOrNull()?.toLong() ?: 0L
            val mins = maxOf(1L, Math.round(seconds / 60.0))
            val durText = "$mins min"

            val stepsList = mutableListOf<String>()
            val legs = route.optJSONArray("legs")
            if (legs != null && legs.length() > 0) {
                val steps = legs.getJSONObject(0).optJSONArray("steps")
                if (steps != null) {
                    for (i in 0 until steps.length()) {
                        val instr = steps.getJSONObject(i)
                            .optJSONObject("navigationInstruction")
                            ?.optString("instructions")
                        if (!instr.isNullOrBlank()) stepsList.add(instr)
                    }
                }
            }

            RouteInfo(
                points = decode(encodedPolyline),
                summary = "$distText, $durText a pie",
                steps = stepsList.joinToString("; ")
            )
        } catch (e: Exception) {
            android.util.Log.e("UbimexRoutes", "Error en computeRoutes", e)
            null
        }
    }

    private fun decode(s: String): List<LatLng> {
        val out = ArrayList<LatLng>(); var i = 0; var lat = 0; var lng = 0
        while (i < s.length) {
            var b: Int; var shift = 0; var res = 0
            do { b = s[i++].code - 63; res = res or ((b and 31) shl shift); shift += 5 } while (b >= 32)
            lat += if (res and 1 != 0) (res shr 1).inv() else res shr 1
            shift = 0; res = 0
            do { b = s[i++].code - 63; res = res or ((b and 31) shl shift); shift += 5 } while (b >= 32)
            lng += if (res and 1 != 0) (res shr 1).inv() else res shr 1
            out.add(LatLng(lat / 1e5, lng / 1e5))
        }
        return out
    }
}