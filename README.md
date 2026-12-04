<div align="center">

# CalmaJoven EC
### Asistente Móvil de Bienestar y Apoyo Emocional Juvenil

**Pontificia Universidad Católica del Ecuador (PUCE)**
Facultad de Hábitat, Infraestructura y Creatividad
Carrera de Ingeniería en Sistemas de Información
Asignatura: Programación Móvil

| | |
|---|---|
| **Autores** | Ariel Chacha · Joan Santacruz · Anthony Rosero · Esteban García |
| **Docente** | Ing. Juan Francisco Chafla A., PhD. |
| **Entregable** | Proyecto Final · Fase 2: Integración total y entrega final |
| **Versión** | 2.0.0 |
| **Licencia** | [MIT](LICENSE) |

</div>

---

## 1. Problema y público objetivo

En Ecuador, la violencia urbana y la ansiedad económica afectan la estabilidad emocional de adolescentes y jóvenes. Existen iniciativas valiosas, como el programa municipal **¿Q+ve?** de Quito, pero muchos chicos no saben identificar lo que sienten ni tienen a mano un canal rápido para pedir ayuda sin miedo.

**CalmaJoven EC** ofrece un espacio seguro en el teléfono:

1. **Test de autoevaluación** (1 a 10) más **preguntas cortas sobre el día** que suman puntos, con diagnóstico orientativo y recomendación.
2. **Guías de respiración** ordenadas según el último resultado, un **consejo del día traducido en el teléfono** y el historial privado de diagnósticos (con las horas de sueño, si se registraron).
3. **Anclaje 5-4-3-2-1 guiado**: el usuario toma una foto y **ML Kit**, dentro del teléfono, le muestra los objetos que reconoce para que los nombre en voz alta.
4. **Red de apoyo en Ecuador**: botón SOS al ECU 911, línea del MSP (171) y un directorio de psicólogos voluntarios con filtro «Solo disponibles», enlace a su chat y solicitud de chat con **frases sugeridas por Smart Reply**.

**Público:** jóvenes de **13 a 25 años** con teléfonos Android de gama de entrada y media. Android tiene el **75.92 %** del mercado móvil del país, por eso la app usa `minSdk 24` y funciona sin conexión.

> CalmaJoven EC no reemplaza la atención profesional. Los resultados son orientativos.

---

## 2. Stack técnico

| Componente | Versión |
|---|---|
| Android Studio | Ladybug 2024.2 (JBR 21) |
| Android Gradle Plugin / Gradle | 8.7.0 / 8.10.2 |
| Kotlin | 2.0.21 (Compose, Serialization y KSP 2.0.21-1.0.28) |
| SDK | `compileSdk 36` · `targetSdk 36` · `minSdk 24` |
| Jetpack Compose BOM | 2024.12.01 (Material 3, Google Fonts descargables) |
| Lifecycle / Navigation | 2.8.7 / 2.8.5 (rutas tipadas `@Serializable`) |
| Room | 2.6.1 (procesado con KSP, esquemas exportados y migraciones) |
| Retrofit / OkHttp | 2.11.0 / 4.12.0, convertidor kotlinx-serialization 1.7.3 |
| ML Kit | Image Labeling 17.0.9 y Smart Reply 17.0.4 (modelos incluidos); Translation 17.0.3 (modelo descargable) |
| Ventanas adaptativas | material3-window-size-class (BOM) |
| Pruebas | JUnit 4, kotlinx-coroutines-test 1.8.1, AndroidX Test y room-testing 2.6.1 |

Todas las versiones viven en [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

---

## 3. Arquitectura: MVVM + Clean Architecture + UDF

```
┌──────────────── UI (presentación) ────────────────────────────────────────────┐
│ *Route (stateful) ──► *Screen (stateless)        ViewModel + SavedStateHandle  │
│        ▲ StateFlow (estado baja)       │ eventos (suben)                       │
└────────┼───────────────────────────────┼───────────────────────────────────────┘
         │                               ▼
┌──────────────── DOMAIN (Kotlin puro, sin Android) ─────────────────────────────┐
│ Modelos inmutables · Casos de uso · Interfaces de repositorio                  │
└──────────────────────────────▲─────────────────────────────────────────────────┘
                               │ implementa (inversión de dependencias)
┌──────────────── DATA (infraestructura) ────────────────────────────────────────┐
│ Repositorios · Room (Entity, DAO, AppDatabase) · Retrofit (DTO, ApiService)    │
│ Mappers · llamadaSegura() · Servidor simulado · ML Kit (ReconocedorMlKit)      │
└────────────────────────────────────────────────────────────────────────────────┘
```

- **Offline-first:** la UI observa solo Room (`Flow`). Retrofit actualiza Room en segundo plano. Sin red, la app muestra la copia local y un aviso tipado.
- **Inyección manual:** [`AppContainer`](app/src/main/java/ec/edu/puce/calmajoven/di/AppContainer.kt) es el único lugar donde se eligen implementaciones. Cada ViewModel tiene una `Factory` que recibe casos de uso.
- **Concurrencia:** Room y Retrofit en `Dispatchers.IO` (`withContext`/`flowOn`). El ordenamiento de ejercicios corre en `Dispatchers.Default`. El hilo principal nunca se bloquea.
- **Estados sellados:** `DiagnosticoUiState` (Idle, Loading, Success, Error) y `RedUiState<T>` para cada operación de red.

### Estructura de paquetes
```
ec.edu.puce.calmajoven/
├── CalmaJovenApp.kt · MainActivity.kt
├── di/AppContainer.kt
├── domain/
│   ├── model/        EvaluacionEmocional, EjercicioRespiracion, PsicologoVoluntario,
│   │                 LineaAyuda, SolicitudChat, NivelEstres, Resultado/ErrorRed
│   ├── repository/   Contratos (interfaces)
│   └── usecase/      EvaluarEstres, GuardarEvaluacion, ObtenerEjerciciosRecomendados,
│                     SincronizarPsicologos, ObtenerDetallePsicologo, SolicitarChat…
├── data/
│   ├── local/        AppDatabase (Singleton), Migraciones, SemillaDatos, entity/, dao/
│   ├── remote/       CalmaJovenApiService, ContenidoApiService, dto/, LlamadaSegura, simulado/
│   ├── ml/           ReconocedorMlKit, TraductorMlKit, SugeridorSmartReply, diccionario de etiquetas
│   ├── mapper/       Entity ⇄ Dominio ⇄ DTO
│   └── repository/   Implementaciones offline-first
└── ui/
    ├── navigation/   NavGraph (NavHost único) y Rutas @Serializable
    ├── screens/      Test, Guías, Apoyo, DetallePsicologo, Anclaje (Route + Screen)
    ├── state/        DiagnosticoUiState, RedUiState, estados por pantalla
    ├── viewmodel/    Test, Guias, Apoyo, DetallePsicologo, Anclaje
    ├── components/   Marcador (ACTION_DIAL), textos, fechas y miniaturas
    └── theme/        Color, Theme (Material You), Type (Google Fonts)
```

### Navegación tipada
| Ruta | Tipo | Pantalla |
|---|---|---|
| `TestRuta` | `data object` | Módulo de formulario resiliente |
| `GuiasRuta` | `data object` | Catálogo con `LazyRow` + `LazyColumn` |
| `AyudaRuta` | `data object` | Directorio y líneas de crisis |
| `DetallePsicologoRuta(psicologoId: Long)` | `data class` | Detalle y sincronización remota (GET, POST, DELETE) |
| `AnclajeRuta` | `data object` | Anclaje guiado con la cámara y ML Kit |

El ViewModel de detalle lee el argumento con `savedStateHandle.toRoute<DetallePsicologoRuta>()`, sin claves de texto.

---

## 4. Base de datos local (Room)

Archivo `calmajoven.db`, versión 3. Los esquemas exportados (1, 2 y 3) están en [`app/schemas/`](app/schemas).

| Tabla | Llave primaria | Columnas | Restricciones |
|---|---|---|---|
| `evaluaciones` | `id` autogenerada | apodo, edad (nullable), puntaje, diagnostico, recomendacion, fecha_registro, horas_sueno (nullable, v2), puntos_dia (v3) | índice en `fecha_registro` |
| `ejercicios_respiracion` | `id` autogenerada | titulo, descripcion, pasos, duracion_minutos, nivel_recomendado | se siembran al crear la base |
| `lineas_ayuda` | `id` autogenerada | nombre, telefono, descripcion, es_principal, orden | `telefono` único; se siembran al crear la base |
| `psicologos` | `id` del servidor | nombre, especialidad, horario, modalidad, ciudad, descripcion, disponible, sincronizado_en, enlace_chat (v3) | caché del API; se reemplaza en una `@Transaction` |
| `preguntas_dia` | `id` del servidor | texto, orden | v3; se siembra y se reemplaza al sincronizar |
| `consejos` | `id` del servidor | texto_original, texto_traducido (nullable) | v3; la traducción se conserva si el texto no cambió |

Los DAO exponen `Flow<List<Entity>>` para lecturas observables y funciones `suspend` para escrituras. El filtro «Solo disponibles» es una consulta propia (`WHERE disponible = 1`): el ViewModel cambia de consulta con `flatMapLatest` cuando el usuario mueve el `Switch`.

**Migraciones** ([`Migraciones.kt`](app/src/main/java/ec/edu/puce/calmajoven/data/local/Migraciones.kt)), sin `fallbackToDestructiveMigration`, así que el historial se conserva:
- **v1 → v2:** columna `horas_sueno`.
- **v2 → v3:** columnas `puntos_dia` y `enlace_chat`, tablas `preguntas_dia` y `consejos` sembradas con consultas parametrizadas.

---

## 5. API REST (Retrofit)

| Verbo | Endpoint | Uso |
|---|---|---|
| `GET` | `psicologos` | Sincroniza el directorio y reemplaza la caché local |
| `GET` | `psicologos/{id}` | Detalle de un voluntario (si falla, se usa la caché) |
| `POST` | `solicitudes` | Crea una solicitud de chat |
| `DELETE` | `solicitudes/{id}` | Cancela la solicitud |
| `GET` | `preguntas.json` | Preguntas del día (servidor de contenido) |
| `GET` | `consejos.json` | Consejos de bienestar en inglés (servidor de contenido) |

Ejemplo de `psicologos` (el mismo JSON está en [`app/src/main/assets/api/psicologos.json`](app/src/main/assets/api/psicologos.json)):
```json
{ "id": "1", "nombre": "Dra. Ana", "especialidad": "Psicología clínica juvenil",
  "horario": "Lun a Vie · 15:00–18:00", "modalidad": "Chat y videollamada",
  "ciudad": "Quito", "descripcion": "…", "disponible": true }
```
Cuerpo de `POST solicitudes`:
```json
{ "psicologoId": "1", "apodo": "Sol", "mensaje": "Quisiera conversar", "estado": "PENDIENTE", "fechaCreacion": 1763500000000 }
```

**Manejo de errores:** `llamadaSegura()` convierte `IOException` en `SinConexion`, HTTP 404 en `NoEncontrado`, otros HTTP en `Servidor(código)` y un JSON inválido en `Desconocido`. Cada caso tiene un mensaje en `strings.xml`.

### Servidor
La app consume el proyecto **CalmaJoven EC** en MockAPI. La URL no se sube al repositorio: cada integrante la pone en su `local.properties` (ignorado por Git) y Gradle la inyecta como `BuildConfig.API_BASE_URL`:
```properties
calmajoven.apiBaseUrl=https://XXXXXXXX.mockapi.io/api/v1/
```

| Recurso | Campos |
|---|---|
| `psicologos` | `nombre`, `especialidad`, `horario`, `modalidad`, `ciudad`, `descripcion`, `enlaceChat` (String, opcional y solo `https`) · `disponible` (Boolean) |
| `solicitudes` | `psicologoId`, `apodo`, `mensaje`, `estado` (String) · `fechaCreacion` (Number) |

- Los cuerpos JSON se envían con `encodeDefaults = true` ([`JsonRed`](app/src/main/java/ec/edu/puce/calmajoven/data/remote/JsonRed.kt)). Si se omiten los campos con su valor por defecto, MockAPI los rellena con datos inventados.
- **Sin URL configurada** (o para desarrollar sin internet) la app usa un servidor simulado dentro de OkHttp con la misma forma JSON. En modo avión responde como un servidor inaccesible.

### Contenido dinámico
El plan gratuito de MockAPI permite solo dos recursos, así que las preguntas del día y los consejos se publican como JSON en la carpeta [`contenido/`](contenido) de este repositorio y la app los descarga desde `raw.githubusercontent.com` (`BuildConfig.CONTENIDO_BASE_URL`, modificable con `calmajoven.contenidoBaseUrl` en `local.properties`). Basta un commit en `main` para cambiarlos, sin reinstalar la app. Sin conexión se usa la copia sembrada en Room.

---

## 6. Identidad visual (Material You)

- **Color dinámico:** en Android 12+ `CalmaJovenTheme` usa `dynamicLightColorScheme` / `dynamicDarkColorScheme` (paleta del fondo de pantalla). En versiones anteriores usa la paleta de marca (menta, azul sereno, arena).
- **Sin colores fijos en la UI:** las pantallas solo leen roles del tema (`primary`, `error`, `surfaceVariant`…). El botón SOS usa `colorScheme.error`.
- **Tipografía:** Nunito desde **Google Fonts descargables** ([`Type.kt`](app/src/main/java/ec/edu/puce/calmajoven/ui/theme/Type.kt)) con verificación de certificados (`font_certs.xml`).
- **Edge-to-edge:** `enableEdgeToEdge()` y `Scaffold` con insets e `imePadding()`.
- **Ventanas adaptativas:** `MainActivity` calcula el `WindowSizeClass`. En ancho compacto la navegación va en una barra inferior; en horizontal, tablets y plegables pasa a un `NavigationRail` y el contenido se limita a 840 dp.

---

## 7. ML Kit en el dispositivo

Todo el procesamiento ocurre en el teléfono: ni fotos ni textos se envían a un servidor.

| Función | API de ML Kit | Dónde |
|---|---|---|
| Traducción offline | Translation (inglés → español) | Consejo del día en Guías. El modelo (~30 MB) se descarga una vez y solo con Wi-Fi; la traducción se guarda en Room. Mientras tanto se muestra el original, marcado en inglés para TalkBack. |
| Frases sugeridas | Smart Reply | Solicitud de chat. Smart Reply solo procesa inglés: recibe el saludo del voluntario en inglés y sus sugerencias se traducen al español antes de mostrarse. |
| Reconocimiento de objetos | Image Labeling | Anclaje 5-4-3-2-1 (detalles abajo). |

El ejercicio **Anclaje 5-4-3-2-1** usa **Image Labeling** con el modelo base incluido en el APK:

- La foto llega de la cámara (`TakePicture` + `FileProvider`, sin permiso `CAMERA`) o del selector de fotos del sistema (sin permisos de almacenamiento).
- [`ReconocedorMlKit`](app/src/main/java/ec/edu/puce/calmajoven/data/ml/ReconocedorMlKit.kt) implementa la interfaz de dominio `ReconocedorImagenes`; decodifica la imagen en `Dispatchers.IO` y espera el resultado con `await()`.
- `ReconocerObjetosUseCase` deja las etiquetas con confianza ≥ 0.6, sin repetidos y como máximo 8. Un diccionario local las traduce al español.
- **Privacidad:** la imagen nunca sale del teléfono y no hace falta internet.

---

## 8. Resiliencia del estado

| Escenario | Solución |
|---|---|
| Rotación | Los ViewModel sobreviven al cambio de configuración. El `NavHost` ocupa el mismo lugar con barra o con riel, así la pestaña y el estado guardado de cada pantalla se conservan. |
| Muerte del proceso | `SavedStateHandle` guarda los campos del test (incluidas las horas de sueño), el id del último resultado (que se vuelve a leer de Room), el formulario y número de la solicitud de chat, el filtro «Solo disponibles» y el resultado del anclaje con las cosas ya nombradas. |
| Contenido sin conexión | Las preguntas del día y los consejos (con su traducción) viven en Room. |
| Cámara abierta | La URI de la foto pendiente vive en `rememberSaveable`: si el sistema mata la app mientras la cámara está abierta, la foto se recupera al volver. |
| Sin conexión | Room es la fuente de verdad: el historial, los ejercicios, las líneas SOS y el directorio en caché siguen visibles. |
| Estado visual | `rememberSaveable` guarda qué tarjeta de ejercicio está desplegada. |

---

## 9. Compilar y probar

```bash
./gradlew :app:assembleDebug
```

En release se genera un APK por arquitectura (`arm64-v8a`, `armeabi-v7a`, `x86_64`) porque las librerías nativas de ML Kit ocupan unos 33 MB cada una; para Google Play se usa `bundleRelease`.

```bash
./gradlew :app:testDebugUnitTest
```

Pruebas instrumentadas (emulador o teléfono conectado):

```bash
./gradlew :app:connectedDebugAndroidTest
```

- **Unitarias (45):** validación y clasificación del test, horas de sueño, preguntas del día, ViewModels (guardado, restauración tras la muerte del proceso, validación en vivo, filtro de disponibles, anclaje), consejo del día y su traducción, Smart Reply, reconocimiento de objetos, enlaces seguros, mappers, parseo de JSON y errores de red.
- **Instrumentadas (6):** DAOs contra SQLite real en memoria (incluida la conservación de traducciones) y las migraciones v1 → v2 y v2 → v3 con `MigrationTestHelper`, validadas contra los esquemas exportados.

---

## 10. Alcance por fase

| Requisito | Fase | Estado |
|---|---|---|
| `libs.versions.toml` centralizado | 1 | ✔ |
| Grafo de navegación tipada (`@Serializable`, argumento `Long`) | 1 | ✔ |
| Pantallas declarativas en Compose con UDF | 1 | ✔ |
| Room: entidades, DAO y `RoomDatabase` Singleton | 1 | ✔ |
| Capa de dominio y contratos de repositorio | 1 | ✔ |
| Retrofit: servicio, DTOs y manejo de errores | 1 | ✔ (MockAPI real; servidor simulado como respaldo) |
| Integración API → Room → Repositorio → ViewModel → UI | 2 | ✔ |
| Room con migración y pruebas instrumentadas | 2 | ✔ |
| Resiliencia con `SavedStateHandle` en todos los formularios y filtros | 2 | ✔ |
| Interfaz final Material 3 / Material You adaptativa | 2 | ✔ |
| ML Kit en el dispositivo: traducción offline, Smart Reply e Image Labeling | 2 | ✔ |
| Contenido dinámico (preguntas y consejos) sin reinstalar | 2 | ✔ |

---

## Licencia

Distribuido bajo licencia MIT. Ver [LICENSE](LICENSE).
© 2026 Ariel Chacha, Joan Santacruz, Anthony Rosero y Esteban García, PUCE.
