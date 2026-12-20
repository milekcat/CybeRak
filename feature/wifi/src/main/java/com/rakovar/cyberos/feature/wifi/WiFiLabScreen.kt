package com.rakovar.cyberos.feature.wifi

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar

@Composable
fun WiFiLabScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = remember { WiFiLabEngine(context) }
    var networks by remember { mutableStateOf<List<WifiNetworkItem>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { RakovarTopBar("Wi-Fi LAB PRO", "Реальное сканирование WifiManager", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    Text(
                        "Android ограничивает частоту фонового Wi-Fi сканирования (throttling: 4 скана / 2 мин). Результаты отображаются только от реального адаптера.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        engine.scanNetworks()
                            .onSuccess { networks = it; errorMsg = null }
                            .onFailure { errorMsg = it.message }
                    }) {
                        Text("Запустить сканирование Wi-Fi")
                    }
                    if (errorMsg != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (networks.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        MetricRow("Найдено сетей", "${networks.size}")
                        MetricRow("Рекомендуемый канал 2.4 ГГц", "${engine.recommendBest24GhzChannel(networks)}")
                    }
                }
            }
            items(networks, key = { it.bssid + it.frequencyMhz }) { item ->
                CyberCard {
                    Text(item.ssid, fontWeight = FontWeight.Bold)
                    MetricRow("BSSID", item.bssid)
                    MetricRow("Сигнал / Канал", "${item.rssiDbm} dBm • Ch ${item.channel} (${item.frequencyMhz} МГц)")
                    MetricRow("Шифрование", "${item.security} • WPS=${if (item.hasWps) "Да" else "Нет"}")
                    MetricRow("Оценка", item.securityRating)
                }
            }
        }
    }
}
