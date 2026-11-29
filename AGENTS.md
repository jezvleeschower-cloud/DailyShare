# AGENTS.md — DailyShare Android

Antes de escribir o modificar código en este repositorio:

1. Lee `docs/04_GUIA_EQUIPO_Y_CONTRATOS.md` y `docs/03_DOCUMENTACION_API.md`.
2. Respeta estrictamente la arquitectura Clean Architecture + Hilt (`core/` + `features/<modulo>/{data,di,domain,presentation}` + `ui/theme/`).
3. Trabaja únicamente dentro del feature asignado al usuario para evitar conflictos de merge con el resto del equipo. No modifiques `core/navigation/Screen.kt`, `core/di/NetworkModule.kt` ni `ui/theme/` salvo que el usuario lo pida explícitamente.
4. Aplica **Clean Code** y **ub-mode** (*First Make it Work → Then Make it Right → Follow Practice*):
   - Sin código duplicado; funciones pequeñas y de propósito único.
   - Lógica de negocio en `domain/usecases/` y `ViewModel`, nunca en `@Composable`.
   - Toda foto capturada debe adjuntar su ubicación (`LocationModel` vía `GpsRepository`) para mostrar dónde se tomó.
5. Verifica siempre la compilación antes de dar por terminada una tarea:
   ```bash
   ./gradlew :app:assembleDebug
   ```
