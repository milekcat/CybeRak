package com.rakovar.cyberos.feature.traffic

import android.content.Intent
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun TrafficInspectorScreen(module: ModuleId, onBack: () -> Unit) {
    val context = LocalContext.current
    val packets by TrafficStatsBus.packets.collectAsState()
    val running by TrafficStatsBus.running.collectAsState()

    Scaffold(topBar = { RakovarTopBar(module.titleRu, "Ограничение реализации", onBack = onBack) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Захват отключён: текущий VPN-движок не пересылает пакеты и может нарушить соединение. Требуется реализация и тестирование транспорта.")
            OutlinedButton(onClick = { context.stopService(Intent(context, RakovarVpnService::class.java)) }) { Text("Остановить сервис") }
        }
    }
}
