# SignalCrow

Visor de antenas de telefonía móvil desarrollado en **Compose Multiplatform** (Android e iOS) con **MapLibre Compose**, cartografía vectorial de **OpenFreeMap** y datos de la API pública de **SignalCrow**.

## Descripción

**SignalCrow** permite explorar antenas y estaciones base de forma fluida y con arranque instantáneo gracias a una estrategia **cache-first** (*stale-while-revalidate*): al abrir la app se muestran inmediatamente la última cámara guardada y las antenas almacenadas en caché local, y en segundo plano se descargan las actualizaciones con caché condicional HTTP (`ETag` / `Last-Modified`) para aplicarlas de forma silenciosa y sin parpadeos.

## Arquitectura (Compose Multiplatform)

- **`composeApp/src/commonMain`**:
  - `model/Antenna.kt`: Modelo serializable, colores por operador y generador GeoJSON compacto.
  - `service/SignalCrowApi.kt`: Cliente HTTP Ktor multiplataforma con soporte `ETag` / `If-Modified-Since` / `304 Not Modified`.
  - `service/AntennaCacheService.kt`: Persistencia local de cámara, estilo, clave API y escritura atómica de antenas + grid espacial O(1).
  - `service/ClusterEngine.kt`: Motor jerárquico de clustering espacial en Kotlin puro.
  - `designsystem/`: Sistema de diseño propio de SignalCrow (100% sin Material Design), con tokens, tema claro/oscuro, iconos vectoriales propios, botones, diálogos, banners, toasts, tarjetas y navegación.
  - `screens/`: `HomeScreen`, `MapScreen` (MapLibre Compose + clustering nativo), `AntennaCardSheet` y `DesignSystemScreen`.
- **`composeApp/src/androidMain`**: Entrada Android (`MainActivity`), almacenamiento con `SharedPreferences` + archivo local y motor HTTP OkHttp.
- **`composeApp/src/iosMain`**: Entrada iOS (`MainViewController`), almacenamiento con `NSUserDefaults` + `NSFileManager` y motor HTTP Darwin.
- **`iosApp/`**: Contenedor SwiftUI para iOS.

## Requisitos previos

- **JDK 17+** (recomendado JDK 21)
- **Android Studio** (con plugin Kotlin Multiplatform) y Android SDK 35
- **Xcode** (para compilar y ejecutar en iOS)

## Compilación y tests

```bash
# Compilar APK debug para Android
./gradlew :composeApp:assembleDebug

# Ejecutar tests unitarios (commonTest / Android)
./gradlew :composeApp:testDebugUnitTest
```
