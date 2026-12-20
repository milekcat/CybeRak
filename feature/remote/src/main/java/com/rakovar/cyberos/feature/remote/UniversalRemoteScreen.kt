package com.rakovar.cyberos.feature.remote

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar

@Composable
fun UniversalRemoteScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = remember { UniversalRemoteEngine(context) }
    val hasIr = remember { engine.isAvailable() }
    var lastStatus by remember { mutableStateOf(if (hasIr) "ИК-передатчик готов (38 кГц)" else "ИК-передатчик не обнаружен на устройстве") }

    Scaffold(
        topBar = { RakovarTopBar("Universal Remote PRO", "ConsumerIrManager (ИК-пульт Redmi 15)", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    MetricRow("ИК-передатчик", if (hasIr) "Доступен (ConsumerIrManager)" else "Не поддерживается")
                    MetricRow("Статус", lastStatus)
                    Text(
                        "Примечание: Redmi 15 оснащён ИК-передатчиком, но не имеет ИК-приёмника — запись сигналов с чужих пультов аппаратно недоступна.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            items(UniversalRemoteEngine.builtInPresets) { cmd ->
                CyberCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(cmd.label, style = MaterialTheme.typography.titleSmall)
                            Text("${cmd.brand} • ${cmd.deviceType}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            enabled = hasIr,
                            onClick = {
                                engine.transmit(cmd)
                                    .onSuccess { lastStatus = "Отправлено: ${cmd.brand} — ${cmd.label}" }
                                    .onFailure { lastStatus = "Ошибка: ${it.message}" }
                            }
                        ) { Text("Отправить") }
                    }
                }
            }
        }
    }
}
