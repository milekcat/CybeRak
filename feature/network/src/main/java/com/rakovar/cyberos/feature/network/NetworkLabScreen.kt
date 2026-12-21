package com.rakovar.cyberos.feature.network

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar
import kotlinx.coroutines.launch

@Composable
fun NetworkLabScreen(onBack: () -> Unit) {
    val engine = remember { NetworkLabEngine() }
    val scope = rememberCoroutineScope()
    var targetHost by remember { mutableStateOf("192.168.1.1") }
    var outputLog by remember { mutableStateOf("Готов к авторизованной сетевой диагностике.") }

    Scaffold(
        topBar = { RakovarTopBar("Network LAB PRO", "Ping, TCP, DNS, TLS, Subnet, WoL", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CyberCard {
                    OutlinedTextField(
                        value = targetHost,
                        onValueChange = { targetHost = it },
                        label = { Text("Целевой хост или IP (собственная сеть)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            scope.launch {
                                val (ok, ms) = engine.pingHost(targetHost.trim())
                                val dns = engine.resolveDns(targetHost.trim())
                                outputLog = "Ping $targetHost: ${if (ok) "Доступен ($ms мс)" else "Нет ответа ($ms мс)"}\nDNS: ${dns.joinToString(", ").ifBlank { "-" }}"
                            }
                        }) { Text("Ping + DNS") }

                        Button(onClick = {
                            scope.launch {
                                val ports = listOf(22, 53, 80, 443, 554, 1883, 8080, 8123)
                                val res = engine.probeTcpPorts(targetHost.trim(), ports)
                                val open = res.filterValues { it }.keys
                                outputLog = "TCP-проверка $targetHost (${ports.joinToString(",")}):\nОткрытые порты: ${open.joinToString(", ").ifEmpty { "не обнаружены" }}"
                            }
                        }) { Text("Порты") }

                        OutlinedButton(onClick = {
                            scope.launch {
                                engine.inspectTlsCertificate(targetHost.trim())
                                    .onSuccess { c ->
                                        outputLog = "TLS ${c.protocol} (${c.cipherSuite})\nSubject: ${c.subject}\nIssuer: ${c.issuer}\nValid until: ${c.validUntil}"
                                    }
                                    .onFailure { e -> outputLog = "TLS ошибка: ${e.message}" }
                            }
                        }) { Text("TLS") }
                    }
                }
            }
            item {
                CyberCard {
                    Text("Журнал диагностики", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(outputLog, style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                val sub = runCatching { engine.calculateSubnet("192.168.1.10", 24) }.getOrNull()
                if (sub != null) {
                    CyberCard {
                        Text("IP / Subnet Calculator (пример /24)", style = MaterialTheme.typography.titleSmall)
                        MetricRow("CIDR", sub.cidr)
                        MetricRow("Диапазон хостов", "${sub.firstHost} – ${sub.lastHost}")
                        MetricRow("Broadcast / Хостов", "${sub.broadcastAddress} (${sub.usableHosts})")
                    }
                }
            }
        }
    }
}
