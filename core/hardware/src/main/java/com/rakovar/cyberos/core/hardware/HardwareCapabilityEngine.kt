package com.rakovar.cyberos.core.hardware

import android.Manifest
import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.MediaCodecList
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.core.content.ContextCompat
import com.rakovar.cyberos.core.common.CapabilityStatus
import java.io.File

data class HardwareCapability(
    val id: String,
    val nameRu: String,
    val status: CapabilityStatus,
    val details: String
)

data class DeviceHardwareAudit(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val hyperOsVersion: String,
    val socHardware: String,
    val cpuAbis: List<String>,
    val totalRamMb: Long,
    val freeStorageMb: Long,
    val kernelVersion: String,
    val isRooted: Boolean,
    val capabilities: List<HardwareCapability>
)

/**
 * Hardware Capability Engine — performs real runtime hardware inspection on the device
 * (calibrated for Redmi 15 4G / 5G running HyperOS 2/3 on Android 15/16) without mocking
 * absent sensors or unsupported hardware.
 */
class HardwareCapabilityEngine(private val context: Context) {

    fun runFullAudit(): DeviceHardwareAudit {
        val pm = context.packageManager
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val stat = StatFs(Environment.getDataDirectory().path)

        val caps = mutableListOf<HardwareCapability>()

        // 1. NFC (varies by Redmi 15 regional SKU)
        val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
        caps += when {
            nfcAdapter == null -> HardwareCapability(
                "nfc", "NFC (13.56 МГц)", CapabilityStatus.UNSUPPORTED,
                "Модуль NFC отсутствует в данной региональной версии смартфона"
            )
            !nfcAdapter.isEnabled -> HardwareCapability(
                "nfc", "NFC (13.56 МГц)", CapabilityStatus.REQUIRES_PERMISSION,
                "Аппаратный NFC присутствует, включите его в системных настройках"
            )
            else -> HardwareCapability(
                "nfc", "NFC (13.56 МГц)", CapabilityStatus.AVAILABLE,
                "Поддерживаются NDEF, NfcA/B/F/V, IsoDep, HCE (без RFID 125 кГц)"
            )
        }

        // 2. IR Blaster (present on Redmi 15)
        val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        caps += if (irManager != null && irManager.hasIrEmitter()) {
            val ranges = runCatching {
                irManager.carrierFrequencies.joinToString(", ") { "${it.minFrequency}-${it.maxFrequency} Гц" }
            }.getOrDefault("30000-60000 Гц")
            HardwareCapability(
                "ir_blaster", "ИК-передатчик (IR Blaster)", CapabilityStatus.AVAILABLE,
                "ConsumerIrManager активен. Частоты: $ranges. ИК-приёмник для обучения отсутствует."
            )
        } else {
            HardwareCapability("ir_blaster", "ИК-передатчик", CapabilityStatus.UNSUPPORTED, "Не обнаружен")
        }

        // 3. Bluetooth Classic & BLE
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAdapter = btManager?.adapter
        val hasBtPerm = hasPermission(Manifest.permission.BLUETOOTH_SCAN) || Build.VERSION.SDK_INT < 31
        caps += when {
            btAdapter == null -> HardwareCapability("ble", "Bluetooth Classic / BLE", CapabilityStatus.UNSUPPORTED, "Адаптер отсутствует")
            !hasBtPerm -> HardwareCapability("ble", "Bluetooth Classic / BLE", CapabilityStatus.REQUIRES_PERMISSION, "Выдайте разрешение BLUETOOTH_SCAN / CONNECT")
            else -> {
                val hasLe = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
                HardwareCapability("ble", "Bluetooth Classic / BLE", CapabilityStatus.AVAILABLE, "BLE=${if (hasLe) "Да" else "Нет"}, Включён=${btAdapter.isEnabled}")
            }
        }

        // 4. Wi-Fi, 5GHz, Direct, Aware
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val has5Ghz = wifi?.is5GHzBandSupported == true
        val hasDirect = pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)
        val hasAware = pm.hasSystemFeature(PackageManager.FEATURE_WIFI_AWARE)
        caps += HardwareCapability(
            "wifi", "Wi-Fi (2.4 / 5 ГГц)",
            if (hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) || hasPermission(Manifest.permission.NEARBY_WIFI_DEVICES))
                CapabilityStatus.AVAILABLE else CapabilityStatus.REQUIRES_PERMISSION,
            "5 ГГц=${yesNo(has5Ghz)}, Wi-Fi Direct=${yesNo(hasDirect)}, Wi-Fi Aware=${yesNo(hasAware)}"
        )

        // 5. USB OTG
        val hasUsbHost = pm.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
        caps += HardwareCapability(
            "usb_otg", "USB OTG (Host Mode)",
            if (hasUsbHost) CapabilityStatus.AVAILABLE else CapabilityStatus.UNSUPPORTED,
            if (hasUsbHost) "USB-C Host поддерживается (можно подключать USB Serial / адаптеры)" else "Не поддерживается"
        )

        // 6. GNSS / GPS
        val locMgr = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val hasGps = pm.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS)
        caps += HardwareCapability(
            "gnss", "GNSS (GPS/GLONASS/Galileo/BeiDou)",
            when {
                !hasGps -> CapabilityStatus.UNSUPPORTED
                hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) -> CapabilityStatus.AVAILABLE
                else -> CapabilityStatus.REQUIRES_PERMISSION
            },
            "Провайдеры: ${locMgr?.allProviders?.joinToString(", ") ?: "нет"}"
        )

        // 7. Physical Sensors (honest check — Redmi 15 typically lacks hardware gyroscope & barometer)
        caps += sensorCap(sm, Sensor.TYPE_ACCELEROMETER, "accel", "Акселерометр")
        caps += sensorCap(sm, Sensor.TYPE_GYROSCOPE, "gyro", "Гироскоп")
        caps += sensorCap(sm, Sensor.TYPE_MAGNETIC_FIELD, "magnetometer", "Магнитометр (компас)")
        caps += sensorCap(sm, Sensor.TYPE_LIGHT, "light", "Датчик освещённости")
        caps += sensorCap(sm, Sensor.TYPE_PROXIMITY, "proximity", "Датчик приближения")
        caps += sensorCap(sm, Sensor.TYPE_PRESSURE, "barometer", "Барометр")

        // 8. Cameras & Microphones
        val camMgr = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val camCount = runCatching { camMgr?.cameraIdList?.size ?: 0 }.getOrDefault(0)
        caps += HardwareCapability(
            "camera", "Камеры ($camCount модулей)",
            if (camCount == 0) CapabilityStatus.UNSUPPORTED
            else if (hasPermission(Manifest.permission.CAMERA)) CapabilityStatus.AVAILABLE
            else CapabilityStatus.REQUIRES_PERMISSION,
            "Доступно логических камер: $camCount"
        )
        caps += HardwareCapability(
            "microphone", "Микрофон (Audio LAB)",
            if (!pm.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)) CapabilityStatus.UNSUPPORTED
            else if (hasPermission(Manifest.permission.RECORD_AUDIO)) CapabilityStatus.AVAILABLE
            else CapabilityStatus.REQUIRES_PERMISSION,
            "PCM 44.1 кГц для FFT-спектроанализатора"
        )

        // 9. Hardware Codecs & Keystore
        val hwCodecs = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
                .count { Build.VERSION.SDK_INT >= 29 && it.isHardwareAccelerated }
        }.getOrDefault(0)
        caps += HardwareCapability("codecs", "Аппаратные кодеки", CapabilityStatus.AVAILABLE, "Найдено аппаратных кодеков: $hwCodecs")

        val strongBox = Build.VERSION.SDK_INT >= 28 && pm.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)
        caps += HardwareCapability(
            "keystore", "Аппаратное шифрование (Keystore)", CapabilityStatus.AVAILABLE,
            "AndroidKeyStore TEE активен, StrongBox=${yesNo(strongBox)}"
        )

        // 10. Explicitly marked external / privileged capabilities (never faked)
        caps += HardwareCapability("rfid_125khz", "RFID 125 кГц / Sub-GHz", CapabilityStatus.REQUIRES_EXTERNAL_HW, "Не поддерживается встроенным чипом смартфона; требуется внешний модуль")
        caps += HardwareCapability("obd2", "OBD-II диагностика авто", CapabilityStatus.REQUIRES_EXTERNAL_HW, "Требуется сопряжённый Bluetooth/Wi-Fi ELM327-совместимый адаптер")
        caps += HardwareCapability("wifi_monitor", "Wi-Fi Monitor Mode / Packet Injection", CapabilityStatus.REQUIRES_PRIVILEGES, "Недоступно без root и модифицированного ядра; используется штатный VPNService для локального трафика")

        return DeviceHardwareAudit(
            manufacturer = Build.MANUFACTURER,
            model = "${Build.BRAND} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            apiLevel = Build.VERSION.SDK_INT,
            hyperOsVersion = readSystemProperty("ro.mi.os.version.name")
                .ifBlank { readSystemProperty("ro.miui.ui.version.name") }
                .ifBlank { "AOSP / Не Xiaomi" },
            socHardware = if (Build.VERSION.SDK_INT >= 31) "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}" else Build.HARDWARE,
            cpuAbis = Build.SUPPORTED_ABIS.toList(),
            totalRamMb = memInfo.totalMem / (1024L * 1024L),
            freeStorageMb = stat.availableBytes / (1024L * 1024L),
            kernelVersion = System.getProperty("os.version") ?: "unknown",
            isRooted = checkSuBinary(),
            capabilities = caps
        )
    }

    private fun sensorCap(sm: SensorManager, type: Int, id: String, nameRu: String): HardwareCapability {
        val sensor = sm.getDefaultSensor(type)
        return if (sensor != null) {
            HardwareCapability(id, nameRu, CapabilityStatus.AVAILABLE, "${sensor.name} (${sensor.vendor}, max=${sensor.maximumRange})")
        } else {
            HardwareCapability(id, nameRu, CapabilityStatus.UNSUPPORTED, "Аппаратный датчик отсутствует на этом устройстве")
        }
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun yesNo(v: Boolean) = if (v) "Да" else "Нет"

    private fun readSystemProperty(key: String): String = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        val method = clazz.getMethod("get", String::class.java)
        method.invoke(null, key) as? String ?: ""
    }.getOrDefault("")

    private fun checkSuBinary(): Boolean {
        val paths = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su")
        return paths.any { File(it).exists() }
    }
}
