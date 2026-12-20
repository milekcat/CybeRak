package com.rakovar.cyberos.feature.sensors

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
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
import kotlin.math.sqrt

@Composable
fun SensorsAndSystemScreen(module: ModuleId, onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    var magUt by remember { mutableStateOf<Float?>(null) }
    var lux by remember { mutableStateOf<Float?>(null) }
    var accelG by remember { mutableStateOf<Float?>(null) }
    var torchOn by remember { mutableStateOf(false) }

    val batteryIntent = remember { context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }
    val batteryPct = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val batteryTempC = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    val batteryMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                when (e.sensor.type) {
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val v = e.values
                        magUt = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
                    }
                    Sensor.TYPE_LIGHT -> lux = e.values[0]
                    Sensor.TYPE_ACCELEROMETER -> {
                        val v = e.values
                        accelG = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        listOf(Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_LIGHT, Sensor.TYPE_ACCELEROMETER).forEach { type ->
            sensorManager.getDefaultSensor(type)?.let {
                sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Scaffold(
        topBar = { RakovarTopBar(module.titleRu, "Реальные показания датчиков (без имитации)", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CyberCard {
                    Text("Живая телеметрия датчиков", style = MaterialTheme.typography.titleSmall)
                    MetricRow("Магнитометр (мкТл)", magUt?.let { "%.2f мкТл".format(it) } ?: "Датчик отсутствует")
                    MetricRow("Освещённость (люкс)", lux?.let { "%.1f лк".format(it) } ?: "Датчик отсутствует")
                    MetricRow("Акселерометр (м/с²)", accelG?.let { "%.2f м/с²".format(it) } ?: "Датчик отсутствует")
                    MetricRow("Барометр / Гироскоп", if (sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE) != null) "Есть" else "Отсутствуют на Redmi 15")
                    Text(
                        "AntiSpy предупреждение: повышенное магнитное поле (мкТл) является лишь косвенным признаком (динамики, металл, проводка) и не доказывает наличие скрытых устройств.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            item {
                CyberCard {
                    Text("Аккумулятор и питание (Redmi 15 — 7000 мА·ч)", style = MaterialTheme.typography.titleSmall)
                    MetricRow("Заряд", "$batteryPct%")
                    MetricRow("Температура / Напряжение", "$batteryTempC °C • $batteryMv мВ")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        runCatching {
                            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                            val backId = cm.cameraIdList.firstOrNull() ?: return@runCatching
                            torchOn = !torchOn
                            cm.setTorchMode(backId, torchOn)
                        }
                    }) { Text(if (torchOn) "Выключить фонарик (SOS)" else "Включить фонарик (SOS)") }
                }
            }
        }
    }
}
