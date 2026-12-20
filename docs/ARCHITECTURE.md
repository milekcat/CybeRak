# Архитектура RAKOVAR CYBER OS — ULTIMATE EDITION

## Принципы
- **Clean Architecture + Modularity**: разделение на `app`, 6 модулей `core/*`, 11 модулей `feature/*`, нативный слой `native/` (NDK C++) и внешний агент `agent/`.
- **Single Core, Zero Duplication**: 48 функциональных направлений (`ModuleRegistry.kt`) маршрутизируются через общие движки (`HardwareCapabilityEngine`, `SecureVaultCrypto`, `RakovarDatabase`, `RakovarNativeBridge`, `EngineeringReport`).
- **Truthful Hardware Gating**: `HardwareCapabilityEngine` при первом запуске и по кнопке «Обновить» проверяет реальные системные сервисы Android и присваивает каждому узлу один из 7 статусов `CapabilityStatus`.
- **Три режима интерфейса**: Простой / Профессиональный / Экспертный с фильтрацией сложности прямо на главном экране.
- **Фирменная дизайн-система**: графитово-чёрные поверхности (`#0A0B0E`, `#14161C`), фирменные красные акценты (`#E52535`), поддержка светлой и тёмной тем Material 3.
