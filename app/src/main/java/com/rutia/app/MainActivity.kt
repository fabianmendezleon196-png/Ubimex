package com.rutia.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import java.util.Locale

val TealPrimary = Color(0xFF009688)
val TealDark = Color(0xFF00796B)
val TealSoft = Color(0xFFE0F2F1)
val RedAction = Color(0xFFD32F2F)
val RedSoft = Color(0xFFFFEBEE)
val OrangeAction = Color(0xFFF46A3E)
val OrangeSoft = Color(0xFFFFF3E0)
val SlateDark = Color(0xFF1E293B)
val SurfaceLight = Color(0xFFF8FAFC)
val CardWhite = Color(0xFFFFFFFF)
val BorderGray = Color(0xFFE2E8F0)

val Teal = TealPrimary
val Orange = OrangeAction
val Purple = Color(0xFF0F766E)
val Red = RedAction
val Blue = Color(0xFF0E7490)
val Cream = SurfaceLight
val VILLAHERMOSA = LatLng(17.9892, -92.9475)

enum class Screen { WELCOME, HOME, ROUTE, REPORT, EVALUATE, EXPLAIN, EMERGENCY }
data class Profile(val name: String, val emoji: String, val scale: Float = 1f)

val PROFILES = listOf(
    Profile("Silla de ruedas", "♿"),
    Profile("Bastón o andador", "🦯"),
    Profile("Adulto mayor", "👵", 1.35f),
    Profile("Niño o niña", "🧒"),
    Profile("Baja visión", "👁️", 1.45f),
    Profile("Coche de bebé", "👶"),
    Profile("Sin limitaciones", "🚶")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { UbimexApp() }
    }
}

@Composable
fun UbimexApp() {
    var screen by remember { mutableStateOf(Screen.WELCOME) }
    var profile by remember { mutableStateOf(PROFILES.last()) }
    var points by remember { mutableIntStateOf(0) }
    val d = LocalDensity.current

    CompositionLocalProvider(LocalDensity provides Density(d.density, profile.scale)) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = TealPrimary,
                onPrimary = Color.White,
                secondary = OrangeAction,
                onSecondary = Color.White,
                background = SurfaceLight,
                surface = CardWhite,
                onSurface = SlateDark
            )
        ) {
            Surface(Modifier.fillMaxSize(), color = CardWhite) {
                Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                    if (screen != Screen.WELCOME) {
                        TopBar(points) {
                            screen = if (screen == Screen.HOME) Screen.WELCOME else Screen.HOME
                        }
                    }
                    when (screen) {
                        Screen.WELCOME -> Welcome(profile, { profile = it }) { screen = Screen.HOME }
                        Screen.HOME -> Home(profile) { screen = it }
                        Screen.ROUTE -> RouteScreen(profile)
                        Screen.REPORT -> PhotoScreen(profile, false) { points += it }
                        Screen.EVALUATE -> PhotoScreen(profile, true) { points += it }
                        Screen.EXPLAIN -> ExplainScreen(profile)
                        Screen.EMERGENCY -> Emergency()
                    }
                }
            }
        }
    }
}

@Composable
fun TopBar(points: Int, onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = TealPrimary,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = "Ubimex",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TealPrimary,
            modifier = Modifier.weight(1f)
        )
        if (points > 0) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = TealSoft
            ) {
                Text(
                    text = "⭐ $points",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TealDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun BigBtn(
    text: String,
    emoji: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = "$emoji  $text",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ResultCard(text: String, title: String? = null) {
    if (text.isBlank()) return
    Card(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(Modifier.padding(16.dp)) {
            if (title != null) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(text, fontSize = 15.sp, color = SlateDark, lineHeight = 22.sp)
        }
    }
}

@Composable
fun Welcome(selected: Profile, onSelect: (Profile) -> Unit, onStart: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CardWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TealSoft,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo de Ubimex",
                    modifier = Modifier.size(40.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Ubimex",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TealPrimary
            )
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(8.dp).clip(CircleShape).background(OrangeAction))
        }
        Text(
            text = "Tu ciudad, a tu medida",
            fontSize = 14.sp,
            color = OrangeAction,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "¿Cómo te movemos hoy?",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SlateDark
        )
        Spacer(Modifier.height(10.dp))

        PROFILES.forEach { p ->
            val on = p == selected
            Surface(
                onClick = { onSelect(p) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (on) RedSoft else CardWhite,
                border = BorderStroke(
                    width = if (on) 1.5.dp else 1.dp,
                    color = if (on) RedAction else BorderGray
                )
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(p.emoji, fontSize = 18.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = p.name,
                        fontSize = 15.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                        color = SlateDark,
                        modifier = Modifier.weight(1f)
                    )
                    if (on) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(RedAction),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        BigBtn("Comenzar", "🚀", RedAction, Modifier.fillMaxWidth(), onStart)
    }
}

fun hasLoc(c: Context) =
    ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
fun lastLoc(c: Context): LatLng? {
    if (!hasLoc(c)) return null
    val lm = c.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val l = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .firstOrNull()
    return l?.let { LatLng(it.latitude, it.longitude) }
}

@Composable
fun Home(profile: Profile, go: (Screen) -> Unit) {
    val ctx = LocalContext.current
    var granted by remember { mutableStateOf(hasLoc(ctx)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }

    val cam = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(VILLAHERMOSA, 14f) }
    LaunchedEffect(granted) { lastLoc(ctx)?.let { cam.move(CameraUpdateFactory.newLatLngZoom(it, 15f)) } }

    Column(
        Modifier
            .fillMaxSize()
            .background(CardWhite)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = if (profile.name.startsWith("Niño")) "¡Hola, explorador! ${profile.emoji}"
            else "Hola ${profile.emoji}",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SlateDark
        )
        Text(
            text = "¿qué necesitas hoy?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SlateDark
        )
        Spacer(Modifier.height(12.dp))

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, BorderGray, RoundedCornerShape(14.dp))
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cam,
                properties = MapProperties(isMyLocationEnabled = granted),
                uiSettings = MapUiSettings(zoomControlsEnabled = true, myLocationButtonEnabled = granted)
            )
        }

        Spacer(Modifier.height(14.dp))
        BigBtn("Ruta accesible", "🧭", RedAction, Modifier.fillMaxWidth()) { go(Screen.ROUTE) }
        Spacer(Modifier.height(10.dp))
        BigBtn("Escanear", "📷", RedAction, Modifier.fillMaxWidth()) { go(Screen.EVALUATE) }
        Spacer(Modifier.height(10.dp))
        BigBtn("Emergencia", "🚨", RedAction, Modifier.fillMaxWidth()) { go(Screen.EMERGENCY) }
    }
}

@Composable
fun RouteScreen(profile: Profile) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var dest by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var advice by remember { mutableStateOf("") }
    val cam = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(VILLAHERMOSA, 14f) }

    fun openInGoogleMaps(rawDest: String) {
        val fullDest = if (
            rawDest.contains("villahermosa", ignoreCase = true) ||
            rawDest.contains("tabasco", ignoreCase = true)
        ) rawDest.trim() else "${rawDest.trim()}, Villahermosa, Tabasco"

        val encoded = Uri.encode(fullDest)
        val navIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded&mode=w")).apply {
            setPackage("com.google.android.apps.maps")
        }

        val launched = runCatching { ctx.startActivity(navIntent) }.isSuccess
        if (!launched) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
            runCatching { ctx.startActivity(fallbackIntent) }
        }
    }

    Column(Modifier.fillMaxSize().padding(14.dp)) {
        OutlinedTextField(
            value = dest,
            onValueChange = { dest = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            label = { Text("¿A dónde vas? (ej. Parque La Choca, Villahermosa)") }
        )
        Spacer(Modifier.height(8.dp))
        BigBtn(
            text = if (loading) "Preparando..." else "Buscar ruta accesible",
            emoji = "🧭",
            color = TealPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (dest.isBlank() || loading) return@BigBtn
            scope.launch {
                loading = true
                advice = ""
                val target = dest.trim()
                openInGoogleMaps(target)

                val rawAdvice = Gemini.ask(
                    "Perfil de la persona: ${profile.name}. Va caminando a '$target' en Villahermosa, Tabasco. " +
                            "Responde en español, lenguaje muy sencillo, máximo 6 líneas: " +
                            "1) Qué considerar para este perfil al caminar por la ciudad. 2) Riesgos probables (banquetas, cruces, escalones, calor o lluvia). " +
                            "3) Consejos prácticos y qué verificar. Aclara que no tienes datos en tiempo real de las banquetas."
                )
                val isError = rawAdvice.startsWith("Error de Gemini") ||
                        rawAdvice.startsWith("Fallo de conexión") ||
                        rawAdvice.startsWith("No se pudo conectar") ||
                        rawAdvice.startsWith("⚠️")
                advice = if (isError) "" else rawAdvice
                loading = false
            }
        }
        Spacer(Modifier.height(10.dp))
        GoogleMap(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)),
            cameraPositionState = cam
        )
        if (advice.isNotBlank()) {
            Box(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                ResultCard(
                    text = advice,
                    title = "Recomendación para tu caminata"
                )
            }
        }
    }
}

@Composable
fun PhotoScreen(profile: Profile, evaluate: Boolean, addPoints: (Int) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val tts = remember {
        var t: TextToSpeech? = null
        t = TextToSpeech(ctx) { t?.language = Locale("es", "MX") }
        t
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) {
        if (it != null) {
            bmp = it
            result = ""
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            runCatching { camera.launch(null) }
                .onFailure { result = "No se pudo abrir la cámara en este dispositivo." }
        } else {
            result = "Permiso de cámara denegado. Actívalo en los ajustes de la app."
        }
    }

    fun openCamera() {
        val granted = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            runCatching { camera.launch(null) }
                .onFailure { result = "No se pudo abrir la cámara en este dispositivo." }
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (evaluate) "🏛️ Evaluar accesibilidad de un lugar" else "📸 Reportar un problema",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SlateDark
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (evaluate) "Toma una foto de la entrada o del espacio."
            else "Toma una foto de la banqueta, bache, poste, alumbrado, etc.",
            fontSize = 15.sp,
            color = Color(0xFF475569)
        )
        Spacer(Modifier.height(12.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardWhite)
                .drawBehind {
                    val stroke = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                    drawRoundRect(
                        color = TealPrimary,
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = stroke
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp!!.asImageBitmap(),
                    contentDescription = "Foto capturada",
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📷", fontSize = 28.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Vista previa de fotografía", fontSize = 14.sp, color = Color(0xFF64748B))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BigBtn("Tomar foto", "📷", TealPrimary, Modifier.fillMaxWidth()) { openCamera() }
        Spacer(Modifier.height(8.dp))
        BigBtn(
            text = if (loading) "Analizando..." else "Analizar con IA",
            emoji = "🤖",
            color = OrangeAction,
            modifier = Modifier.fillMaxWidth()
        ) {
            val b = bmp ?: run { result = "Primero toma una foto 📷"; return@BigBtn }
            if (loading) return@BigBtn
            scope.launch {
                loading = true
                result = Gemini.ask(
                    if (evaluate)
                        "Eres experto en accesibilidad universal. Perfil de la persona: ${profile.name}. Analiza la foto y responde en español sencillo: " +
                                "SEMÁFORO (🟢 accesible / 🟡 parcial / 🔴 no accesible), CALIFICACIÓN 1-10, qué barreras ves (escalones, rampas, anchos, pisos, señalización), " +
                                "y 3 recomendaciones concretas. Máximo 8 líneas."
                    else
                        "Eres asistente de reportes ciudadanos de Villahermosa, Tabasco. Analiza la foto y responde en español sencillo con este formato: " +
                                "PROBLEMA: ... | CATEGORÍA: (movilidad, seguridad, alumbrado, servicios, espacio público o emergencia) | PRIORIDAD: (Alta/Media/Baja) | " +
                                "AFECTA A: (qué grupos) | DEPENDENCIA SUGERIDA: ... | TEXTO DEL REPORTE: (2 líneas listas para enviar).",
                    b
                )
                if (!result.startsWith("⚠️") && !result.startsWith("Error") && !result.startsWith("No se pudo")) {
                    addPoints(10)
                }
                loading = false
            }
        }

        if (result.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            BigBtn("Voz alta", "🔊", TealDark, Modifier.fillMaxWidth()) {
                runCatching {
                    tts.speak(result, TextToSpeech.QUEUE_FLUSH, null, "ubimex_photo")
                }
            }
        }

        ResultCard(
            text = result,
            title = if (result.isNotBlank()) "Análisis con IA" else null
        )
    }
}

@Composable
fun ExplainScreen(profile: Profile) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val tts = remember {
        var t: TextToSpeech? = null
        t = TextToSpeech(ctx) { t?.language = Locale("es", "MX") }
        t
    }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("💬 Explícame fácil", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SlateDark)
        Text("Pega un aviso, trámite o convocatoria del municipio.", fontSize = 15.sp, color = Color(0xFF475569))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
            shape = RoundedCornerShape(14.dp),
            label = { Text("Texto original") }
        )
        Spacer(Modifier.height(10.dp))
        BigBtn(
            text = if (loading) "Simplificando..." else "Explícamelo fácil",
            emoji = "✨",
            color = TealPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (text.isBlank() || loading) return@BigBtn
            scope.launch {
                loading = true
                result = Gemini.ask(
                    "Explica este texto de información pública en lenguaje claro para una persona con perfil '${profile.name}'. " +
                            "Usa palabras simples, frases cortas y este formato: ✅ DE QUÉ SE TRATA (1 línea), 📋 PASOS (lista numerada), " +
                            "📅 FECHAS Y LUGARES, 📎 QUÉ NECESITO LLEVAR.\n\nTEXTO:\n$text"
                )
                loading = false
            }
        }
        if (result.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            BigBtn("Leer en voz alta", "🔊", OrangeAction, Modifier.fillMaxWidth()) {
                tts.speak(result, TextToSpeech.QUEUE_FLUSH, null, "ubimex")
            }
        }
        ResultCard(text = result, title = if (result.isNotBlank()) "Explicación simplificada" else null)
    }
}

@Composable
fun Emergency() {
    val ctx = LocalContext.current
    fun open(i: Intent) { runCatching { ctx.startActivity(i) } }
    fun maps(q: String) = open(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(q)}")))

    Column(
        Modifier
            .fillMaxSize()
            .background(CardWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("🚨 Modo emergencia", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = RedAction)
        Text("Elige una opción para recibir ayuda.", fontSize = 14.sp, color = Color(0xFF475569))
        BigBtn("Llamar al 911", "📞", RedAction, Modifier.fillMaxWidth().height(76.dp)) {
            open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:911")))
        }
        BigBtn("Hospital más cercano", "🏥", TealPrimary, Modifier.fillMaxWidth()) { maps("hospital") }
        BigBtn("Refugio temporal", "🏠", OrangeAction, Modifier.fillMaxWidth()) { maps("refugio temporal protección civil") }
        BigBtn("Farmacia", "💊", Color(0xFF0E7490), Modifier.fillMaxWidth()) { maps("farmacia") }
        BigBtn("Protección Civil", "🛟", Color(0xFF134E4A), Modifier.fillMaxWidth()) { maps("protección civil") }
    }
}