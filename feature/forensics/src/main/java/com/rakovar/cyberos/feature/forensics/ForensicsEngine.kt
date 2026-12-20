package com.rakovar.cyberos.feature.forensics

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.rakovar.cyberos.nativebridge.RakovarNativeBridge
import java.security.MessageDigest

data class FileForensicReport(
    val sizeBytes: Int,
    val detectedSignature: String,
    val shannonEntropy: Double,
    val md5: String,
    val sha1: String,
    val sha256: String,
    val sha512: String,
    val hexPreview: String
)

object ForensicsEngine {
    fun analyzeBytes(bytes: ByteArray): FileForensicReport {
        fun hash(alg: String): String =
            MessageDigest.getInstance(alg).digest(bytes).joinToString("") { "%02x".format(it) }
        val sig = detectMagic(bytes)
        val hex = bytes.take(64).joinToString(" ") { "%02X".format(it) }
        return FileForensicReport(
            sizeBytes = bytes.size,
            detectedSignature = sig,
            shannonEntropy = RakovarNativeBridge.shannonEntropy(bytes),
            md5 = hash("MD5"),
            sha1 = hash("SHA-1"),
            sha256 = hash("SHA-256"),
            sha512 = hash("SHA-512"),
            hexPreview = hex
        )
    }

    fun detectMagic(b: ByteArray): String {
        if (b.size < 4) return "Слишком малый размер"
        val h = b.take(4).joinToString("") { "%02X".format(it) }
        return when {
            h.startsWith("504B0304") -> "ZIP / APK / DOCX / JAR"
            h.startsWith("25504446") -> "PDF Document"
            h.startsWith("89504E47") -> "PNG Image"
            h.startsWith("FFD8FF") -> "JPEG Image"
            h.startsWith("7F454C46") -> "ELF Binary (Linux/Android .so)"
            h.startsWith("6465780A") -> "Android DEX Bytecode"
            h.startsWith("53514C69") -> "SQLite 3 Database"
            h.startsWith("D4C3B2A1") || h.startsWith("A1B2C3D4") -> "PCAP Network Capture"
            else -> "Неизвестная сигнатура ($h)"
        }
    }

    fun auditInstalledPackagesCount(context: Context): Pair<Int, Int> {
        val pm = context.packageManager
        val pkgs = if (Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(0)
        }
        val userApps = pkgs.count { (it.applicationInfo?.flags ?: 0) and android.content.pm.ApplicationInfo.FLAG_SYSTEM == 0 }
        return pkgs.size to userApps
    }
}
