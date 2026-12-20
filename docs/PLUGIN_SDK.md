# Документация Plugin SDK (`:core:plugin-sdk`)

- Плагин реализует интерфейс `RakovarPlugin` с метаданными `PluginManifest` (`pluginId`, `version`, `minHostApi`, `requiredPermissions`, `sha256Payload`, `ed25519OrRsaSignatureBase64`).
- Перед регистрацией `PluginSignatureVerifier` проверяет цифровую подпись RSA-SHA256 по доверенному открытому ключу.
- **Запрещено** автоматическое скачивание и исполнение неподписанного кода.
