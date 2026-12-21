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
    private fun safe(value: String): String =
        if (redactSecrets) redactSensitive(value) else value

    fun toPlainText(): String = buildString {
        val fmt = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss z", Locale.US
        )
        appendLine("====================================================")
        appendLine("RAKOVAR CYBER OS — ULTIMATE EDITION | ОТЧЁТ")
        appendLine("====================================================")
        appendLine("Название: ${safe(title)}")
        appendLine("Тип исследования: ${safe(investigationType)}")
        appendLine("Дата: ${fmt.format(Date(timestampMs))}")
        appendLine("Источник данных: ${safe(dataSource)}")
        appendLine("Степень достоверности: ${confidence.ruLabel}")
        appendLine()
        appendLine("--- РЕЗУЛЬТАТЫ ---")
        findings.forEach { (k, v) ->
            appendLine("• ${safe(k)}: ${safe(v)}")
        }
        appendLine()
        appendLine("--- ОГРАНИЧЕНИЯ ПРОВЕРКИ ---")
        limitations.forEach { appendLine("• ${safe(it)}") }
        appendLine()
        appendLine("--- РЕКОМЕНДАЦИИ ---")
        recommendations.forEach { appendLine("• ${safe(it)}") }
    }

    private fun jsonString(value: String): String = buildString {
        append('"')
        for (c in safe(value)) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                else -> {
                    if (c.code < 32) {
                        append("\\u")
                        append(c.code.toString(16).padStart(4, '0'))
                    } else {
                        append(c)
                    }
                }
            }
        }
        append('"')
    }

    fun toJson(): String {
        val findingsJson = findings.joinToString(",") { (k, v) ->
            """{"key":${jsonString(k)},"value":${jsonString(v)}}"""
        }
        val limJson = limitations.joinToString(",") {
            jsonString(it)
        }
        val recJson = recommendations.joinToString(",") {
            jsonString(it)
        }
        return """{"title":${jsonString(title)},"type":${jsonString(investigationType)},"source":${jsonString(dataSource)},"timestampMs":$timestampMs,"confidence":${jsonString(confidence.name)},"findings":[$findingsJson],"limitations":[$limJson],"recommendations":[$recJson]}"""
    }

    private fun csvString(value: String): String {
        val cleaned = safe(value)
        val guarded = if (
            cleaned.trimStart().firstOrNull() in
            listOf('=', '+', '-', '@')
        ) "'" + cleaned else cleaned
        return "\"" + guarded.replace("\"", "\"\"") + "\""
    }

    fun toCsv(): String = buildString {
        appendLine("key,value")
        findings.forEach { (k, v) ->
            appendLine("${csvString(k)},${csvString(v)}")
        }
    }

    companion object {
        private val secretRegex = Regex(
            """(?i)\b(password|token|secret|apikey|api_key|authorization|bearer)\b(?:\s*[:=]\s*|\s+)(?:bearer\s+)?(?:"[^"]*"|'[^']*'|[^\s,;]+)"""
        )

        fun redactSensitive(input: String): String =
            secretRegex.replace(input) {
                "${it.groupValues[1]}=[REDACTED]"
            }
    }
}
