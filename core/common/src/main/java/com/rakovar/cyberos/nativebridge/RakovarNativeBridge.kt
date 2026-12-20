package com.rakovar.cyberos.nativebridge

import kotlin.math.ln

object RakovarNativeBridge {
    private val nativeLoaded: Boolean = runCatching {
        System.loadLibrary("rakovar_native")
        true
    }.getOrDefault(false)

    private external fun computeEntropy(data: ByteArray): Double
    private external fun ipv4Checksum(header: ByteArray, length: Int): Int

    fun shannonEntropy(data: ByteArray): Double {
        if (nativeLoaded) return computeEntropy(data)
        if (data.isEmpty()) return 0.0
        val freq = IntArray(256)
        for (b in data) freq[b.toInt() and 0xFF]++
        val n = data.size.toDouble()
        var h = 0.0
        for (c in freq) {
            if (c > 0) {
                val p = c / n
                h -= p * (ln(p) / ln(2.0))
            }
        }
        return h
    }

    fun checksumIpv4(header: ByteArray, length: Int = header.size): Int {
        if (nativeLoaded) return ipv4Checksum(header, length)
        var sum = 0
        var i = 0
        while (i + 1 < length) {
            sum += ((header[i].toInt() and 0xFF) shl 8) or (header[i + 1].toInt() and 0xFF)
            i += 2
        }
        if ((length and 1) != 0) sum += (header[length - 1].toInt() and 0xFF) shl 8
        while ((sum ushr 16) != 0) sum = (sum and 0xFFFF) + (sum ushr 16)
        return sum.inv() and 0xFFFF
    }
}
