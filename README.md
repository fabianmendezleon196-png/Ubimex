<p align="center">
  <img src="docs/logo-ubimex.png" alt="Logo Ubimex" width="180" />
</p>

# Ubimex

> **Tu ciudad, a tu medida.** Aplicación móvil nativa para Android enfocada en la movilidad urbana inclusiva y el acceso claro a la información del entorno.

* **Equipo:** Ctrl-Z
* Integrantes: David Alexander Méndez León, José Raúl Zuñiga Montejo y Daniel Francisco Gonzalez May
* **Campus:** Campus Villahermosa
* **Alineación ODS:** ODS 10 (Reducción de las desigualdades) y ODS 11 (Ciudades y comunidades sostenibles)

---

## 1. Resumen ejecutivo

**Ubimex** es una aplicación móvil para Android enfocada en la movilidad urbana inclusiva y el acceso a información clara en la ciudad. Ayuda a habitantes que enfrentan barreras físicas o falta de datos accesibles —como personas con movilidad reducida, adultos mayores, personas con baja visión o familias con coche de bebé— a elegir trayectos más adecuados, reportar incidencias, evaluar espacios con fotografía y acceder a opciones de emergencia. Combina visualización cartográfica con **Maps SDK for Android** e inteligencia artificial con **Gemini** para clasificar rutas según las necesidades del usuario y describir entornos o información en lenguaje claro.

---

## 2. Boceto y concepto

### El problema
Las ciudades y la información pública rara vez se diseñan pensando en la diversidad de necesidades de sus habitantes. Al desplazarse por entornos urbanos, las personas pueden encontrarse con banquetas en mal estado, falta de rampas, desniveles o información confusa sobre los espacios y servicios disponibles, lo que limita su autonomía y participación cotidiana.

### Propuesta de solución
Ubimex ofrece una experiencia móvil sencilla, de alto contraste y centrada en las necesidades del usuario al momento de moverse. Desde la selección del perfil o forma de desplazamiento en el inicio, la app conecta mapas interactivos con asistencia de **Gemini** para orientar rutas, facilitar reportes ciudadanos, evaluar la accesibilidad de un lugar mediante foto y brindar accesos rápidos ante situaciones de emergencia.

### Alineación con los ODS 10 y 11
* **ODS 11 (Ciudades y comunidades sostenibles):** Promueve entornos urbanos más inclusivos, seguros y accesibles mediante la orientación de rutas, la identificación de condiciones del espacio público y el acceso a servicios comunitarios.
* **ODS 10 (Reducción de las desigualdades):** Contribuye a cerrar las brechas de acceso a la información y a la movilidad cotidiana para grupos en situación de vulnerabilidad, ofreciendo explicaciones claras y opciones adaptadas.

---

* **Enlace interactivo:** [Ver prototipo completo de Ubimex en Figma](https://www.figma.com/proto/Z9CHsGiPLSuLkfBkPr3Qd6/Sin-t%C3%ADtulo?node-id=0-1&t=YuQGJWD4zBZXp7VP-1)

### Vistas principales (`413 x 932 px`)
| Inicio / Perfil de movilidad | Mapa y opciones principales | Modo Emergencia | Evaluar lugar con IA |
| :---: | :---: | :---: | :---: |
| ![Inicio](docs/pantalla-1-inicio.png) | ![Mapa](docs/pantalla-2-mapa.png) | ![Emergencia](docs/pantalla-3-emergencia.png) | ![Evaluar](docs/pantalla-4-evaluar.png) |

---

## 3. Documentación funcional

* **Selección de movilidad o perfil inicial:** Permite indicar cómo se desplaza el usuario (*Silla de ruedas*, *Bastón o andador*, *Adulto mayor*, *Niño o niña*, *Baja visión*, *Coche de bebé* o *Sin limitaciones*) para orientar la experiencia desde el inicio.
* **Mapa interactivo y consulta de rutas:** Muestra un mapa con controles de ubicación y zoom (`+` / `-`), y permite consultar o trazar rutas accesibles de forma clara.
* **Clasificación e información de rutas con Gemini:** Evalúa y clasifica opciones de ruta según la solicitud o necesidad del usuario y entrega información en lenguaje claro.
* **Evaluación de accesibilidad de un lugar por foto:** Permite capturar una fotografía de la entrada o de un espacio y solicitar a Gemini una descripción de lo que hay alrededor.
* **Reporte ciudadano:** Facilita levantar reportes sobre incidencias o condiciones del entorno urbano.
* **Asistencia / explicación ("Explícame"):** Proporciona información o explicaciones sencillas sobre puntos, rutas o avisos del entorno [PENDIENTE: confirmar flujo exacto de la pantalla "Explícame"].
* **Modo emergencia:** Ofrece acceso rápido a opciones críticas como llamar al 911, ubicar el hospital más cercano, refugio temporal, farmacia o Protección Civil.

---

## 4. Documentación técnica

### Arquitectura general
La aplicación opera como un cliente móvil nativo en **Android** estructurado en tres capas principales:
1. **Capa de interfaz (UI/UX):** Pantallas diseñadas bajo estándares de accesibilidad y alto contraste con dimensiones base de `413 x 932 px` (paleta blanco hueso `#F8FAFC`, verde esmeralda `#00A896`, turquesa `#028090` y acento coral `#F26444`).
2. **Capa de mapas:** Integración de **Maps SDK for Android** sobre un proyecto configurado en **Google Cloud** (`ubimex-515916`) para renderizar mapas y visualizar rutas.
3. **Capa de inteligencia artificial:** Conexión con la **API de Gemini** mediante clave de API administrada en Google Cloud (`UBIMEX`) para procesamiento de lenguaje natural y análisis visual a partir de imágenes.

### Stack tecnológico
* **Entorno de desarrollo móvil:** Android Studio [PENDIENTE: confirmar lenguaje principal en el repositorio, p. ej. Kotlin o Java].
* **Diseño y prototipado:** Figma.
* **Mapas y nube:** Google Cloud Platform, **Maps SDK for Android**.
* **Inteligencia artificial:** **Gemini API**.
* **Control de versiones:** Git y GitHub.

### Configuración de APIs y Servicios en la Nube

Para habilitar las funciones de geolocalización, trazado de rutas e inteligencia artificial en **Ubimex**, se configuró un proyecto dedicado en **Google Cloud Platform** (`ubimex-515916`) con las siguientes integraciones:

1. **Maps SDK for Android (Google Maps Platform):**
   Se utiliza para renderizar el mapa interactivo directamente dentro de la interfaz móvil nativa en Android Studio, permitiendo mostrar la ubicación actual del usuario, puntos de referencia y el trazado visual de las rutas accesibles.
   ![Documentación Maps SDK for Android](docs/api-maps-sdk.png)

2. **Proyecto en Google Cloud (`UBIMEX`):**
   Centraliza la administración de los servicios, cuotas y credenciales necesarias para conectar la aplicación móvil con las APIs de mapas e inteligencia artificial de Google.
   ![Proyecto UBIMEX en Google Cloud](docs/gcp-proyecto-ubimex.png)

3. **Gemini API (Clave de autenticación):**
   Se generó una clave de API dedicada dentro del proyecto para conectar la app con los modelos de Gemini. Esta integración permite clasificar las opciones de ruta según las necesidades del usuario, traducir información a lenguaje claro y analizar fotografías en la función *Evaluar lugar*.
   > **Nota de seguridad:** Por buenas prácticas de desarrollo, la clave de API real se mantiene protegida fuera del repositorio público mediante variables locales (`local.properties`).
   ![Configuración de API Key de Gemini](docs/api-gemini-key.png)

### Integración de Gemini en el flujo de la app
* **Clasificación y explicación de rutas:** Gemini recibe las preferencias o solicitudes del usuario y ordena/resume las alternativas de ruta en lenguaje claro.
* **Análisis visual de espacios ("Evaluar lugar"):** A partir de la fotografía tomada por el usuario, Gemini analiza el entorno visible y genera una descripción clara de los elementos y condiciones presentes alrededor.
* [PENDIENTE: documentar prompts exactos, modelo específico invocado en código y manejo de respuestas/errores en el cliente Android.]

---

## 5. Manual de usuario

### Cómo acceder o instalar la app
1. Abre la aplicación **Ubimex** en tu dispositivo Android (o instala el compilado de prueba proporcionado por el equipo desde Android Studio / enlace del proyecto) [PENDIENTE: agregar enlace de descarga o APK si aplica].
2. Acepta los permisos solicitados (como ubicación o cámara) cuando quieras usar el mapa o tomar una foto de un lugar.

### Cómo usar Ubimex paso a paso
1. **Elige cómo te mueves hoy:** En la pantalla de inicio, selecciona la opción que mejor describa tu necesidad o traslado actual (por ejemplo, *Silla de ruedas*, *Adulto mayor*, *Baja visión*, *Coche de bebé*, entre otras) y pulsa **Comenzar**.
2. **Explora el mapa y tus opciones:** En la vista principal verás el mapa con botones para centrar tu ubicación y acercar o alejar (`+` / `-`). Desde ahí puedes ir a **Ruta accesible**, **Reportar**, **Explícame** o **EMERGENCIA**.
3. **Evalúa un lugar con tu cámara:** Entra a **Evaluar accesibilidad de un lugar**, toma una foto de la entrada o del espacio y presiona **Analizar con IA** para leer la descripción de lo que hay alrededor.
4. **Usa el Modo emergencia si lo necesitas:** Pulsa **EMERGENCIA** para acceder directamente a opciones como **Llamar al 911**, **Hospital más cercano**, **Refugio temporal**, **Farmacia** o **Protección Civil**.

---

## 6. Accesibilidad e impacto

### Qué hace inclusiva a la app
* **Diseño de alto contraste y lectura clara:** Uso de fondos claros, textos legibles y botones amplios fáciles de identificar.
* **Enfoque centrado en las necesidades del usuario:** Permite indicar distintos tipos de movilidad o condición desde el primer paso y recibir explicaciones en lenguaje sencillo en lugar de descripciones técnicas o confusas.
* **Apoyo visual con IA:** Ayuda a interpretar entornos físicos a partir de una fotografía para tomar decisiones con mayor seguridad.

### Impacto esperado
Ubimex busca que las personas con barreras de movilidad o dificultades para acceder a información urbana clara puedan desplazarse, consultar su entorno y reaccionar ante emergencias con mayor autonomía, confianza y equidad en su vida diaria.

### Enlace del prototipo demostrable
* **Enlace interactivo:
* **Enlace interactivo:** (https://drive.google.com/file/d/1zN0kYWgy_gRwMd8Ol0x6-HN8GZT24dhb/view?usp=sharing)
### Enlace del picth
**Enlace interactivo:**(https://drive.google.com/file/d/1wNpZx5pdGePU6JaaXm6wOlFQy4TFkiRa/view?usp=sharing)
