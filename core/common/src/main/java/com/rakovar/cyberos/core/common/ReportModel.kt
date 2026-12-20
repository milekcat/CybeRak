package com.rakovar.cyberos.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EngineeringReport(
    val title: String,
    val investigationType: String,
    val dataSource: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val confidence: ConfidenceLevel,
    val limitations: List<String>,
    val findings: List<Pair<String, String>>,
    val recommendations: List<String>,
    val redactSecrets: Boolean = true
) {
    fun toPlainText(): String = buildString {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US)
        appendLine("====================================================")
        appendLine("RAKOVAR CYBER OS — ULTIMATE EDITION | ОТЧЁТ")
        appendLine("====================================================")
        appendLine("Название: $title")
        appendLine("Тип исследования: $investigationType")
        appendLine("Дата: ${fmt.format(Date(timestampMs))}")
        appendLine("Источник данных: $dataSource")
        appendLine("Степень достоверности: ${confidence.ruLabel}")
        appendLine()
        appendLine("--- РЕЗУЛЬТАТЫ ---")
        findings.forEach { (k, v) ->
            val safeVal = if (redactSecrets) redactSensitive(v) else v
            appendLine("• $k: $safeVal")
        }
        appendLine()
        appendLine("--- ОГРАНИЧЕНИЯ ПРОВЕРКИ ---")
        limitations.forEach { appendLine("• $it") }
        appendLine()
        appendLine("--- РЕКОМЕНДАЦИИ ---")
        recommendations.forEach { appendLine("• $it") }
    }

    fun toJson(): String {
        val esc: (String) -> String = { s ->
            val v = if (redactSecrets) redactSensitive(s) else s
            v.replace("\\", "\\\\").replace(""", "\\"").replace("
", "\\n")
        }
        val findingsJson = findings.joinToString(",") { (k, v) -> "{"key":"${esc(k)}","value":"${esc(v)}"}" }
        val limJson = limitations.joinToString(",") { ""${esc(it)}"" }
        val recJson = recommendations.joinToString(",") { ""${esc(it)}"" }
        return "{"title":"${esc(title)}","type":"${esc(investigationType)}","source":"${esc(dataSource)}","timestampMs":$timestampMs,"confidence":"${confidence.name}","findings":[$findingsJson],"limitations":[$limJson],"recommendations":[$recJson]}"
    }

    fun toCsv(): String = buildString {
        appendLine("key,value")
        findings.forEach { (k, v) ->
            val sv = (if (redactSecrets) redactSensitive(v) else v).replace(""", """")
            appendLine(""${k.replace(""", """")}","$sv"")
        }
    }

    companion object {
        private val secretRegex = Regex("(?i)(password|token|secret|apikey|api_key|bearer)\s*[:=]\s*\S+")
        fun redactSensitive(input: String): String =
            secretRegex.replace(input) { "${it.groupValues[1]}=[REDACTED]" }
    }
}
