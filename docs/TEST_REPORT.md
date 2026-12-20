# Отчёт тестирования

## 1. Автоматические тесты в песочнице (выполнены)
- `agent/tests/test_agent.py` (`unittest`): **3/3 PASSED**
  - `test_unauthenticated_request_rejected` (HTTP 401 без подписи)
  - `test_authenticated_telemetry_and_files` (HTTP 200, проверка JSON-телеметрии и листинга)
  - `test_path_traversal_blocked` (`PermissionError` при попытке `../../etc`)
- `scripts/verify_project.py`: **PASSED** (проверены все 18 Gradle-модулей, синтаксис XML, паритет локализации RU/EN, 48+ уникальных модулей в `ModuleRegistry.kt`, отсутствие приватных ключей).

## 2. Тесты Android (`app/src/test/.../RakovarCoreUnitTests.kt`)
Написаны JUnit 4 тесты для `ModuleId`, `NetworkLabEngine.calculateSubnet`, `WiFiLabEngine.freqToChannel`, `UniversalRemoteEngine.encodeNec32`, `TotpGenerator` (RFC 6238 test vector), `PasswordGenerator`, `EngineeringReport.redactSensitive` и `RakovarNativeBridge.shannonEntropy`.
**Статус**: ожидают запуска `./gradlew :app:testDebugUnitTest` на машине с JDK 17 + Android SDK.
