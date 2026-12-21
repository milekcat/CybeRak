package com.rakovar.cyberos.feature.smarthome

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL

object SsdpDiscoveryClient {
    /** Real SSDP M-SEARCH multicast discovery on local LAN (239.255.255.250:1900). */
    suspend fun discover(timeoutMs: Int = 2500): List<String> = withContext(Dispatchers.IO) {
        val found = linkedSetOf<String>()
        runCatching {
            val msg = "M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: ssdp:all\r\n\r\n"
            DatagramSocket().use { sock ->
                sock.soTimeout = timeoutMs
                val data = msg.toByteArray()
                sock.send(DatagramPacket(data, data.size, InetAddress.getByName("239.255.255.250"), 1900))
                val buf = ByteArray(2048)
                val end = System.currentTimeMillis() + timeoutMs
                while (System.currentTimeMillis() < end) {
                    val p = DatagramPacket(buf, buf.size)
                    try {
                        sock.receive(p)
                        val text = String(p.data, 0, p.length)
                        val server = text.lines().firstOrNull { it.startsWith("SERVER:", true) } ?: "UPnP/SSDP"
                        found.add("${p.address.hostAddress} — ${server.trim()}")
                    } catch (_: Exception) {
                        break
                    }
                }
            }
        }
        found.toList()
    }
}

@Composable
fun SmartHomeAndDevicesScreen(module: ModuleId, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var endpointUrl by remember { mutableStateOf("http://192.168.1.1") }
    var log by remember { mutableStateOf("Готов к авторизованному подключению в локальной сети.") }

    Scaffold(
        topBar = { RakovarTopBar(module.titleRu, module.descriptionRu, onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    OutlinedTextField(
                        value = endpointUrl,
                        onValueChange = { endpointUrl = it },
                        label = { Text("Адрес локального узла / хаба / роутера / камеры") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            scope.launch {
                                log = "Выполняется SSDP/UPnP поиск в LAN…"
                                val res = SsdpDiscoveryClient.discover()
                                log = if (res.isEmpty()) "SSDP-устройства не ответили (проверьте Wi-Fi LAN)."
                                else "Найдено SSDP-устройств (${res.size}):\n" + res.joinToString("\n")
                            }
                        }) { Text("SSDP / UPnP поиск") }

                        OutlinedButton(onClick = {
                            scope.launch {
                                val resp = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val conn = (URL(endpointUrl.trim()).openConnection() as HttpURLConnection).apply {
                                            connectTimeout = 3000; readTimeout = 3000; requestMethod = "GET"
                                        }
                                        "HTTP ${conn.responseCode} (${conn.headerFields["Server"]?.firstOrNull() ?: "unknown"})"
                                    }.getOrElse { "Ошибка: ${it.message}" }
                                }
                                log = "Проверка $endpointUrl: $resp"
                            }
                        }) { Text("Проверить API") }
                    }
                }
            }
            item {
                CyberCard {
                    Text("Результат", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(log, style = MaterialTheme.typography.bodySmall)
                    if (module == ModuleId.AUTO_LAB) {
                        Spacer(Modifier.height(6.dp))
                        MetricRow("OBD-II", "Требуется внешний Bluetooth/Wi-Fi ELM327 адаптер")
                        MetricRow("Radio/Rolling Code", "Аппаратно не поддерживается и запрещено ТЗ")
                    }
                }
            }
        }
    }
}
