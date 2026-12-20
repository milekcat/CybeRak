package com.rakovar.cyberos.feature.forensics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar

@Composable
fun ForensicsHubScreen(module: ModuleId, onBack: () -> Unit) {
    val context = LocalContext.current
    var sampleText by remember { mutableStateOf("RAKOVAR-EVIDENCE-CHECK") }
    val report = remember(sampleText) { ForensicsEngine.analyzeBytes(sampleText.toByteArray()) }
    val (totalApps, userApps) = remember { ForensicsEngine.auditInstalledPackagesCount(context) }

    Scaffold(
        topBar = { RakovarTopBar(module.titleRu, "Неизменяемые оригиналы • Хэши • Статический анализ", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    Text("Инспектор данных / Хэш-калькулятор / Энтропия", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = sampleText,
                        onValueChange = { sampleText = it },
                        label = { Text("Введите строку или выберите файл для анализа") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    MetricRow("Размер / Сигнатура", "${report.sizeBytes} Б • ${report.detectedSignature}")
                    MetricRow("Энтропия Шеннона", "%.4f бит/байт".format(report.shannonEntropy))
                    MetricRow("MD5", report.md5)
                    MetricRow("SHA-256", report.sha256.take(32) + "…")
                    MetricRow("HEX", report.hexPreview.take(47))
                }
            }
            item {
                CyberCard {
                    Text("Аудит установленных приложений (Android API)", style = MaterialTheme.typography.titleSmall)
                    MetricRow("Видимых пакетов", "$totalApps (пользовательских: $userApps)")
                    Text(
                        "Без системных привилегий и root анализ ограничен файлами, явно предоставленными пользователем, и метаданными, открытыми Android PackageManager.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
