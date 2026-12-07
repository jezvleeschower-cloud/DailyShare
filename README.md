# DailyShare — Android + FastAPI

Aplicación móvil nativa en Android (**Kotlin + Jetpack Compose + Material 3**) para diario personal multimedia, calendario visual de recuerdos y coordinación familiar privada (*Centro Familiar*).

---

## Arquitectura y Stack Tecnológico

- **Arquitectura:** MVVM + Clean Architecture (`data/`, `domain/`, `presentation/`, `di/`)
- **UI:** Jetpack Compose + Material 3 (`collectAsStateWithLifecycle`, `UiState` inmutable)
- **Navegación:** Navigation Compose (`Screen.kt`, `AppNavHost.kt`, `MainAppScreen.kt`)
- **Inyección de dependencias:** Hilt (`@HiltViewModel`, `@Inject`, `@Binds`/`@Provides`)
- **Red y Serialización:** Retrofit 3 + `kotlinx.serialization` (`@Serializable`) + OkHttp (`AuthInterceptor`)
- **Persistencia local:** Room (`DailyShareDatabase`) con caché offline para `Timeline`
- **Notificaciones Push:** Firebase Cloud Messaging (`FCMNotificationService`) + Firebase Admin SDK en FastAPI
- **Hardware integrado:** Cámara + GPS automático (`LocationManager` + `Geocoder`), Audio (`MediaRecorder` / `MediaPlayer`) y Notificaciones (`AlarmManager` + FCM)
- **Dependencias:** Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`)

---

## URL de la API y Backend

- **API en producción (HTTPS):** `https://18.204.112.209.sslip.io/dailyshare/api/v1/`
- **Documentación interactiva (Swagger):** `https://18.204.112.209.sslip.io/dailyshare/docs`
- **Backend FastAPI local (si se ejecuta en desarrollo):**
  ```bash
  cd dailyshare-api
  pip install -r requirements.txt
  # Colocar firebase-adminsdk.json en la raíz de dailyshare-api (ignorado en Git)
  uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
  ```
  > Para emulador Android local, cambiar `BASE_URL` en `NetworkModule.kt` a `http://10.0.2.2:8000/api/v1/`.

---

## Ejecución de la App Android

1. Colocar el archivo **`google-services.json`** descargado de Firebase Console (package `com.dailyshare.app`) dentro de `app/google-services.json`. *(Este archivo está ignorado en `.gitignore` por seguridad).*
2. Compilar APK Debug:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Ejecutar pruebas unitarias (UseCases y ViewModels con Fakes):
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Instalar y abrir en emulador o dispositivo físico desde Android Studio (`Run 'app'`).

---

## Equipo (Parejas)

- **Dev 1:** `auth`, `onboarding`, `timeline`, `calendar` (`lolxd121`)
- **Dev 2:** `entry_editor`, `family_hub`, `family_group`, `core/hardware` (`jezvleeschower-cloud`)
