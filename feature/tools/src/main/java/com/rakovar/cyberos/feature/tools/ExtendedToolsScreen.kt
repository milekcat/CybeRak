package com.rakovar.cyberos.feature.tools

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rakovar.cyberos.core.common.ConfidenceLevel
import com.rakovar.cyberos.core.common.EngineeringReport
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.security.PasswordGenerator
import com.rakovar.cyberos.core.security.TotpGenerator
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket

class LocalLanHttpServer(private val port: Int = 8765) {
    private var serverSocket: ServerSocket? = null
    @Volatile var isRunning: Boolean = false
        private set

    /** Binds strictly to loopback/LAN interface — never exposed to public internet by default. */
    fun start(bindAddress: String = "127.0.0.1") {
        if (isRunning) return
        isRunning = true
        Thread {
            runCatching {
                serverSocket = ServerSocket(port, 8, InetAddress.getByName(bindAddress))
                while (isRunning) {
                    val client = serverSocket?.accept() ?: break
                    client.use { sock ->
                        sock.soTimeout = 3000
                        val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                        reader.readLine()
                        val body = """{"app":"RAKOVAR CYBER OS","status":"ok","scope":"local_only"}"""
                        val resp = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\nConnection: close\r\n\r\n$body"
                        sock.getOutputStream().write(resp.toByteArray())
                    }
                }
            }
            isRunning = false
        }.start()
    }

    fun stop() {
        isRunning = false
        runCatching { serverSocket?.close() }
        serverSocket = null
    }
}

@Composable
fun ExtendedToolsScreen(module: ModuleId, onBack: () -> Unit) {
    var generatedPwd by remember { mutableStateOf(PasswordGenerator.generate(20, true)) }
    var totpSecret by remember { mutableStateOf("JBSWY3DPEHPK3PXP") }
    val totpCode = remember(totpSecret) { runCatching { TotpGenerator.generateCode(totpSecret) }.getOrDefault("------") }
    val httpServer = remember { LocalLanHttpServer(8765) }
    var serverRunning by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { httpServer.stop() } }

    Scaffold(
        topBar = { RakovarTopBar(module.titleRu, module.descriptionRu, onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    Text("Secure Vault • Генератор паролей и TOTP (RFC 6238)", style = MaterialTheme.typography.titleSmall)
                    MetricRow("Случайный пароль", generatedPwd)
                    Button(onClick = { generatedPwd = PasswordGenerator.generate(24, true) }) {
                        Text("Сгенерировать новый (24 симв.)")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = totpSecret,
                        onValueChange = { totpSecret = it },
                        label = { Text("Base32 TOTP секрет") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    MetricRow("Текущий TOTP код", totpCode)
                }
            }
            item {
                CyberCard {
                    Text("Local Server PRO (только loopback / LAN)", style = MaterialTheme.typography.titleSmall)
                    MetricRow("Состояние HTTP :8765", if (serverRunning) "Запущен (127.0.0.1:8765)" else "Остановлен")
                    Button(onClick = {
                        if (serverRunning) { httpServer.stop(); serverRunning = false }
                        else { httpServer.start("127.0.0.1"); serverRunning = true }
                    }) { Text(if (serverRunning) "Остановить локальный сервер" else "Запустить локальный HTTP-сервер") }
                }
            }
            item {
                val sampleReport = remember {
                    EngineeringReport(
                        title = "Диагностика модуля ${module.titleRu}",
                        investigationType = module.category.ruTitle,
                        dataSource = "Локальный контроллер Android SDK",
                        confidence = ConfidenceLevel.CONFIRMED,
                        limitations = listOf("Без root-прав", "Только собственные устройства"),
                        findings = listOf("Модуль" to module.titleRu, "Шифрование" to "AndroidKeyStore AES-256-GCM"),
                        recommendations = listOf("Храните резервные копии в зашифрованном виде")
                    )
                }
                CyberCard {
                    Text("Предпросмотр отчёта (TXT / JSON / CSV)", style = MaterialTheme.typography.titleSmall)
                    Text(sampleReport.toPlainText(), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
