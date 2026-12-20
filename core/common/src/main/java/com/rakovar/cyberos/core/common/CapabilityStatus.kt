package com.rakovar.cyberos.core.common

enum class CapabilityStatus(val ruLabel: String, val enLabel: String) {
    AVAILABLE("Доступна", "Available"),
    REQUIRES_PERMISSION("Доступна после выдачи разрешения", "Available after permission"),
    REQUIRES_PAIRING("Доступна после сопряжения", "Available after pairing"),
    REQUIRES_PRIVILEGES("Требует системных привилегий", "Requires system privileges"),
    REQUIRES_EXTERNAL_HW("Требует внешнего оборудования", "Requires external hardware"),
    UNSUPPORTED("Не поддерживается устройством", "Not supported by device"),
    UNCHECKED("Не проверена", "Not checked")
}

enum class InterfaceMode(val ruLabel: String, val enLabel: String) {
    SIMPLE("Простой", "Simple"),
    PROFESSIONAL("Профессиональный", "Professional"),
    EXPERT("Экспертный", "Expert")
}

enum class ConfidenceLevel(val ruLabel: String) {
    CONFIRMED("Подтверждено"),
    HIGH("Высокая достоверность"),
    MEDIUM("Средняя достоверность"),
    INDIRECT("Косвенный признак")
}
