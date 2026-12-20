package com.rakovar.cyberos.core.common

enum class ModuleCategory(val ruTitle: String, val enTitle: String) {
    NETWORK_RF("Сети и радио", "Network & RF"),
    HARDWARE_IOT("Устройства и IoT", "Hardware & IoT"),
    SECURITY_FORENSICS("Безопасность и криминалистика", "Security & Forensics"),
    SENSORS_LAB("Датчики и электроника", "Sensors & Electronics"),
    SYSTEM_AUTOMATION("Система, ИИ и утилиты", "System, AI & Tools")
}

enum class ModuleId(
    val index: Int,
    val route: String,
    val titleRu: String,
    val titleEn: String,
    val category: ModuleCategory,
    val minMode: InterfaceMode = InterfaceMode.SIMPLE,
    val descriptionRu: String
) {
    UNIVERSAL_RADAR(1, "universal_radar", "Universal Radar", "Universal Radar", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "Единое ядро обнаружения устройств (LAN/BLE/mDNS/SSDP)"),
    WIFI_LAB(2, "wifi_lab", "Wi-Fi LAB", "Wi-Fi LAB", ModuleCategory.NETWORK_RF, InterfaceMode.SIMPLE, "Сканирование, каналы, RSSI, аудит WPA/WPS, QR-подключение"),
    NETWORK_LAB(3, "network_lab", "Network LAB", "Network LAB", ModuleCategory.NETWORK_RF, InterfaceMode.SIMPLE, "LAN Scanner, Ping, TCP/UDP, DNS, RDAP, TLS, IP Calc, WoL"),
    ROUTER_CONTROL(4, "router_control", "Router Control", "Router Control", ModuleCategory.NETWORK_RF, InterfaceMode.PROFESSIONAL, "Управление OpenWrt, MikroTik, Keenetic, ASUS, TP-Link, Ubiquiti"),
    BLUETOOTH_LAB(5, "bluetooth_lab", "Bluetooth LAB", "Bluetooth LAB", ModuleCategory.NETWORK_RF, InterfaceMode.SIMPLE, "BLE/Classic сканер, advertising, GATT Explorer, RSSI"),
    NFC_LAB(6, "nfc_lab", "NFC LAB", "NFC LAB", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "Чтение/запись NDEF, UID, HEX-дамп, HCE"),
    DIGITAL_KEYS(7, "digital_keys", "Digital Keys", "Digital Keys", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "Учётные записи совместимых цифровых ключей и HCE"),
    UNIVERSAL_REMOTE(8, "universal_remote", "Universal Remote", "Universal Remote", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "ИК-пульт (ConsumerIrManager) и сетевое управление техникой"),
    RADIO_LAB(9, "radio_lab", "Radio LAB", "Radio LAB", ModuleCategory.NETWORK_RF, InterfaceMode.EXPERT, "Анализ радиопараметров, сотовой сети и внешнего SDR (USB OTG)"),
    CCTV_CENTER(10, "cctv_center", "CCTV Center", "CCTV Center", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "ONVIF Discovery, RTSP/MJPEG/WebRTC для своих камер"),
    SMART_HOME(11, "smart_home", "Smart Home", "Smart Home", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "Home Assistant, MQTT, ESPHome, Tasmota, WLED, Matter, Shelly"),
    AUTO_LAB(12, "auto_lab", "Auto LAB", "Auto LAB", ModuleCategory.HARDWARE_IOT, InterfaceMode.SIMPLE, "Журнал поездок, ТО, GPS-телеметрия, OBD-II (с адаптером)"),
    ANTISPY(13, "antispy", "AntiSpy", "AntiSpy", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.SIMPLE, "Аудит помещений: сеть, BLE-трекеры, оптика, магнитометр"),
    LINUX_KALI(14, "linux_kali", "Linux & Kali", "Linux & Kali", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.EXPERT, "Интеграция Termux / PRoot / Kali NetHunter Rootless"),
    PC_CONTROL(15, "pc_control", "PC Control", "PC Control", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Управление ПК через сопряжённый RAKOVAR Agent"),
    TRAFFIC_INSPECTOR(16, "traffic_inspector", "Traffic Inspector", "Traffic Inspector", ModuleCategory.NETWORK_RF, InterfaceMode.PROFESSIONAL, "VPN Service захват локального трафика, DNS/TCP/UDP, PCAP"),
    DIGITAL_FORENSICS(17, "digital_forensics", "Digital Forensics", "Digital Forensics", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Криминалистика файлов, хэши, сигнатуры, неизменяемые оригиналы"),
    OSINT(18, "osint", "OSINT", "OSINT", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.PROFESSIONAL, "DNS/SPF/DKIM/DMARC, RDAP, CT Logs, публичные сертификаты"),
    SYSTEM_MONITOR(19, "system_monitor", "System Monitor", "System Monitor", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.SIMPLE, "CPU, RAM, АКБ, температура, самодиагностика оборудования"),
    USB_LAB(20, "usb_lab", "USB LAB", "USB LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.PROFESSIONAL, "Инспектор USB OTG устройств, дескрипторы, USB Serial"),
    AUDIO_LAB(21, "audio_lab", "Audio LAB", "Audio LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.SIMPLE, "Спектроанализатор FFT, генератор тонов, ориентировочный шумомер"),
    MAGNETIC_LAB(22, "magnetic_lab", "Magnetic LAB", "Magnetic LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.SIMPLE, "3-осевой магнитометр (мкТл), компас, фиксация аномалий"),
    ELECTRONICS_LAB(23, "electronics_lab", "Electronics LAB", "Electronics LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.SIMPLE, "Люксметр, уровень, калькулятор резисторов и цепей"),
    CAMERA_AI(24, "camera_ai", "Camera AI", "Camera AI", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.SIMPLE, "OCR, QR/штрихкоды, распознавание маркировок, детектор цвета"),
    CRYPTO_LAB(25, "crypto_lab", "Crypto LAB", "Crypto LAB", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.PROFESSIONAL, "AES-256-GCM, SHA-256/512, Base64/Hex, генератор ключей"),
    FIREWALL(26, "firewall", "Firewall", "Firewall", ModuleCategory.NETWORK_RF, InterfaceMode.PROFESSIONAL, "Локальный VPN-firewall, DNS-фильтрация, белые/чёрные списки"),
    LOCAL_SERVER(27, "local_server", "Local Server", "Local Server", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Локальный HTTP/файловый сервер в LAN без выхода в интернет"),
    GPS_LAB(28, "gps_lab", "GPS LAB", "GPS LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.SIMPLE, "Монитор GNSS (GPS/GLONASS/Galileo/BeiDou), треки, экспорт GPX"),
    QR_SCANNER(29, "qr_scanner", "QR Scanner", "QR Scanner", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.SIMPLE, "Сканирование и генерация QR (Wi-Fi, URL, текст, контакты)"),
    SECURE_VAULT(30, "secure_vault", "Secure Vault", "Secure Vault", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.SIMPLE, "Android Keystore хранилище секретов, SSH-ключей и профилей"),
    AUTOMATION(31, "automation", "Automation", "Automation", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Конструктор сценариев: триггеры, условия, действия, журнал"),
    AI_ENGINE(32, "ai_engine", "AI Engine", "AI Engine", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Локальная классификация устройств, разбор логов и рекомендаций"),
    DEVICE_DATABASE(33, "device_database", "Device Database", "Device Database", ModuleCategory.HARDWARE_IOT, InterfaceMode.PROFESSIONAL, "Офлайн-база OUI, ИК-команд, GATT, CVE и профилей"),
    DEVELOPER_TOOLS(34, "developer_tools", "Developer Tools", "Developer Tools", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.EXPERT, "JSON/XML/Regex, JWT декодер, Base64, Epoch, HTTP-тестер"),
    REPORTS(35, "reports", "Reports", "Reports", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.SIMPLE, "Экспорт отчётов PDF, JSON, CSV, TXT, HTML, PCAP, GPX, ZIP"),
    EMERGENCY_LAB(36, "emergency_lab", "Emergency LAB", "Emergency LAB", ModuleCategory.SENSORS_LAB, InterfaceMode.SIMPLE, "SOS-фонарик, азбука Морзе, экстренные контакты, офлайн-памятки"),
    VULNERABILITY_LAB(37, "vulnerability_lab", "Vulnerability LAB", "Vulnerability LAB", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Офлайн-каталог CVE/CVSS/KEV, проверка TLS/HTTP/CORS/Wi-Fi"),
    HEX_EDITOR(38, "hex_editor", "HEX Editor", "HEX Editor", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Просмотр и сравнение бинарных файлов в HEX/ASCII"),
    APK_ANALYZER(39, "apk_analyzer", "APK Analyzer", "APK Analyzer", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Инспектор APK: Manifest, разрешения, подписи, DEX, строки, YARA"),
    FILE_INSPECTOR(40, "file_inspector", "File Inspector", "File Inspector", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.PROFESSIONAL, "Магические байты, энтропия, хэши, дубликаты, архивы"),
    TIMELINE_ANALYSIS(41, "timeline_analysis", "Timeline Analysis", "Timeline Analysis", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Хронология файловых и сетевых событий по выбранным каталогам"),
    METADATA_ANALYZER(42, "metadata_analyzer", "Metadata Analyzer", "Metadata Analyzer", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.PROFESSIONAL, "Извлечение EXIF, метаданных медиафайлов и документов"),
    SECURITY_AUDIT(43, "security_audit", "Security Audit", "Security Audit", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.SIMPLE, "Аудит безопасности самого смартфона (приложения, права, VPN)"),
    PASSWORD_MANAGER(44, "password_manager", "Password Manager", "Password Manager", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.SIMPLE, "Менеджер паролей, генератор и TOTP (RFC 6238) в Keystore"),
    CLOUD_INTEGRATIONS(45, "cloud_integrations", "Cloud Integrations", "Cloud Integrations", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Опциональная синхронизация WebDAV / Nextcloud / S3"),
    REMOTE_AGENT(46, "remote_agent", "Remote Agent", "Remote Agent", ModuleCategory.SYSTEM_AUTOMATION, InterfaceMode.PROFESSIONAL, "Сопряжение и управление собственными RAKOVAR Agent"),
    CYBER_RANGE(47, "cyber_range", "Cyber Range", "Cyber Range", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.PROFESSIONAL, "Изолированная учебная лаборатория: криптография, логи, CTF"),
    CASE_MANAGER(48, "case_manager", "Case Manager", "Case Manager", ModuleCategory.SECURITY_FORENSICS, InterfaceMode.EXPERT, "Управление криминалистическими делами и цепочкой хранения");

    companion object {
        fun fromRoute(route: String): ModuleId = entries.firstOrNull { it.route == route } ?: UNIVERSAL_RADAR
    }
}
