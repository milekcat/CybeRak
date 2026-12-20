# Матрица фактической готовности модулей

> В соответствии с разделом 45 ТЗ, ни одна функция, требующая компиляции APK и проверки на физическом Redmi 15, не объявляется «проверенной на устройстве» до локальной сборки и прогона на смартфоне.

| Модуль / Слой | Статус в коде | Проверено в песочнице | Требует проверки на физическом Redmi 15 |
|---|---|---|---|
| `core:common`, `core:ui`, `core:database`, `core:security`, `core:plugin-sdk` | Реализованы полностью (Kotlin) | Статическая проверка структуры и XML | Запуск JUnit / AndroidKeyStore TEE |
| `core:hardware` (`HardwareCapabilityEngine`) | Реализован (реальные Android API) | Статическая проверка | Проверка всех датчиков на Redmi 15 |
| `native` (`rakovar_native.cpp`) | Реализован (C++ NDK + Kotlin fallback) | Статическая проверка | Сборка CMake под `arm64-v8a` |
| `feature:dashboard` (48 модулей, 3 режима, поиск) | Реализован (Jetpack Compose) | Статическая проверка | UI/UX проверка на экране 6.9" 144 Гц |
| `feature:wifi`, `feature:network`, `feature:traffic` | Реализованы (WifiManager, Socket, VpnService, PCAP) | Статическая проверка | Реальное сканирование LAN/Wi-Fi/VPN |
| `feature:bluetooth`, `feature:nfc`, `feature:remote` | Реализованы (BLE, NfcAdapter, ConsumerIrManager) | Статическая проверка | Проверка ИК-пульта, BLE и NFC на Redmi 15 |
| `feature:smarthome`, `feature:forensics`, `feature:sensors`, `feature:tools` | Реализованы (SSDP, Hash/Entropy, SensorManager, HTTP LAN, TOTP) | Статическая проверка | Полевые тесты на устройстве |
| `agent/rakovar_agent.py` (Python Agent для ПК) | Реализован полностью | **Пройдены автотесты `unittest` (3/3)** | Проверка в локальной сети с Android-клиентом |
