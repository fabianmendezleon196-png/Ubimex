# Rutia – Tu ciudad, a tu medida (ODS 11)

## Cómo abrirlo
1. Descomprime el ZIP.
2. Android Studio → File → Open → carpeta `Rutia`. Espera el "Gradle Sync".
3. Abre `local.properties` y pega tus llaves:
   MAPS_API_KEY=...     (Google Cloud → Maps SDK for Android + Directions API)
   GEMINI_API_KEY=...   (https://aistudio.google.com/apikey)
4. Run ▶ en un celular o emulador con Google Play.

## Dónde se usa cada API
- Google Maps: Home.kt/MainActivity.kt (mapa), Services.kt → Directions (ruta a pie).
- Gemini: Services.kt → `Gemini.ask()` (rutas, reportes con foto, evaluar lugar, resumen claro).
- Cambiar modelo de IA: constante MODEL en Services.kt.
