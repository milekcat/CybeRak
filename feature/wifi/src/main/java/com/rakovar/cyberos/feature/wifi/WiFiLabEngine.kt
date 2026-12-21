package com.rakovar.cyberos.feature.wifi

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat

data class WifiNetworkItem(
    val ssid: String,
    val bssid: String,
    val rssiDbm: Int,
    val frequencyMhz: Int,
    val channel: Int,
    val security: String,
    val hasWps: Boolean,
    val securityRating: String
)

class WiFiLabEngine(private val context: Context) {
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    fun hasScanPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun scanNetworks(): Result<List<WifiNetworkItem>> {
        val wm = wifiManager ?: return Result.failure(IllegalStateException("Wi-Fi адаптер недоступен"))
        if (!hasScanPermission()) return Result.failure(SecurityException("Требуется разрешение ACCESS_FINE_LOCATION"))
        @Suppress("DEPRECATION")
        wm.startScan()
        val list = wm.scanResults.orEmpty().map { mapResult(it) }.sortedByDescending { it.rssiDbm }
        return Result.success(list)
    }

    fun recommendBest24GhzChannel(items: List<WifiNetworkItem>): Int {
        val candidates = listOf(1, 6, 11)
        val counts = candidates.associateWith { ch -> items.count { it.channel in (ch - 2)..(ch + 2) } }
        return counts.minByOrNull { it.value }?.key ?: 1
    }

    fun buildWifiQrString(ssid: String, password: String, security: String = "WPA"): String =
        "WIFI:T:$security;S:${ssid.replace(";", "\\;")};P:${password.replace(";", "\\;")};;"

    private fun mapResult(r: ScanResult): WifiNetworkItem {
        val caps = r.capabilities.orEmpty()
        val sec = when {
            caps.contains("SAE") || caps.contains("WPA3") -> "WPA3"
            caps.contains("WPA2") -> "WPA2"
            caps.contains("WPA") -> "WPA (устаревший)"
            caps.contains("WEP") -> "WEP (небезопасный)"
            else -> "OPEN (без шифрования)"
        }
        val hasWps = caps.contains("WPS")
        val rating = when {
            sec.startsWith("WPA3") -> "Высокий"
            sec == "WPA2" && !hasWps -> "Хороший"
            sec == "WPA2" && hasWps -> "Средний (активен WPS)"
            else -> "Низкий — рекомендуется WPA2/WPA3"
        }
        @Suppress("DEPRECATION")
        val ssidVal = r.SSID.orEmpty().ifBlank { "<Скрытый SSID>" }
        return WifiNetworkItem(
            ssid = ssidVal,
            bssid = r.BSSID.orEmpty(),
            rssiDbm = r.level,
            frequencyMhz = r.frequency,
            channel = freqToChannel(r.frequency),
            security = sec,
            hasWps = hasWps,
            securityRating = rating
        )
    }

    companion object {
        fun freqToChannel(freqMhz: Int): Int = when {
            freqMhz == 2484 -> 14
            freqMhz in 2412..2472 -> (freqMhz - 2407) / 5
            freqMhz in 5170..5825 -> (freqMhz - 5000) / 5
            freqMhz in 5955..7115 -> (freqMhz - 5950) / 5
            else -> 0
        }
    }
}
