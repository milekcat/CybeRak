package com.rakovar.cyberos.feature.bluetooth

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rakovar.cyberos.core.ui.components.CyberCard
import com.rakovar.cyberos.core.ui.components.MetricRow
import com.rakovar.cyberos.core.ui.components.RakovarTopBar

data class BleDeviceItem(val address: String, val name: String, val rssi: Int, val connectable: Boolean)

@SuppressLint("MissingPermission")
@Composable
fun BluetoothLabScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val btManager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager }
    var scanning by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Нажмите «Сканировать BLE» для поиска ближайших устройств.") }
    val devices = remember { mutableStateMapOf<String, BleDeviceItem>() }

    val permissions = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        statusText = if (result.values.all { it }) "Разрешения получены. Запустите сканирование." else "Разрешения не предоставлены."
    }
    val callback = remember {
        object : ScanCallback() {
            override fun onScanFailed(errorCode: Int) { scanning = false; statusText = "Ошибка BLE: $errorCode" }
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val dev = result.device ?: return
                val addr = dev.address ?: return
                val name = runCatching { dev.name }.getOrNull().orEmpty().ifBlank { "Без имени" }
                val conn = if (Build.VERSION.SDK_INT >= 26) result.isConnectable else true
                devices[addr] = BleDeviceItem(addr, name, result.rssi, conn)
            }
        }
    }

    LaunchedEffect(scanning) {
        if (scanning) {
            kotlinx.coroutines.delay(15000)
            runCatching { btManager?.adapter?.bluetoothLeScanner?.stopScan(callback) }
            scanning = false
            statusText = "Сканирование завершено. Найдено: ${devices.size}"
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            if (scanning) runCatching { btManager?.adapter?.bluetoothLeScanner?.stopScan(callback) }
        }
    }

    Scaffold(
        topBar = { RakovarTopBar("Bluetooth LAB PRO", "BLE сканер, RSSI и GATT", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }) { Text("Управление своими подключениями") }
                    Text(statusText, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val hasPerm = permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
                        val scanner = if (hasPerm) runCatching { btManager?.adapter?.bluetoothLeScanner }.getOrNull() else null
                        if (!hasPerm) {
                            launcher.launch(permissions)
                        } else if (scanner == null) {
                            statusText = "Bluetooth выключен или BLE сканер недоступен."
                        } else if (!scanning) {
                            devices.clear()
                            runCatching { scanner.startScan(callback) }.onSuccess { scanning = true; statusText = "Сканирование BLE активно…" }.onFailure { statusText = "Не удалось запустить BLE: ${it.message}" }
                        } else {
                            scanner.stopScan(callback)
                            scanning = false
                            statusText = "Сканирование остановлено. Найдено: ${devices.size}"
                        }
                    }) { Text(if (scanning) "Остановить BLE-скан" else "Сканировать BLE") }
                }
            }
            items(devices.values.sortedByDescending { it.rssi }, key = { it.address }) { d ->
                CyberCard {
                    Text(d.name, fontWeight = FontWeight.Bold)
                    MetricRow("MAC / Address", d.address)
                    MetricRow("RSSI / GATT", "${d.rssi} dBm • ${if (d.connectable) "Подключаемый" else "Маяк (Beacon)"}")
                }
            }
        }
    }
}
