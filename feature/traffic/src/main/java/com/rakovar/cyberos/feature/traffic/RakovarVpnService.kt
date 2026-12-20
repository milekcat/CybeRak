package com.rakovar.cyberos.feature.traffic

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class CapturedPacketMeta(
    val timestampMs: Long,
    val protocol: String,
    val srcIp: String,
    val dstIp: String,
    val srcPort: Int,
    val dstPort: Int,
    val lengthBytes: Int,
    val blocked: Boolean = false
)

object TrafficStatsBus {
    private val _packets = MutableStateFlow<List<CapturedPacketMeta>>(emptyList())
    val packets: StateFlow<List<CapturedPacketMeta>> = _packets
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running
    val blockedIps: MutableSet<String> = mutableSetOf()

    fun setRunning(value: Boolean) { _running.value = value }
    fun append(meta: CapturedPacketMeta) {
        _packets.value = (_packets.value + meta).takeLast(500)
    }
    fun clear() { _packets.value = emptyList() }
}

/**
 * Local Android VpnService capturing ONLY this smartphone's accessible IPv4 packet metadata
 * (no TLS MITM, no decryption of third-party traffic, no capture of other LAN hosts).
 */
class RakovarVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    @Volatile private var active = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCapture()
            stopSelf()
            return START_NOT_STICKY
        }
        startCapture()
        return START_STICKY
    }

    private fun startCapture() {
        if (active) return
        val builder = Builder()
            .setSession("RAKOVAR Traffic Inspector")
            .addAddress("10.76.0.2", 32)
            .addDnsServer("1.1.1.1")
            .setMtu(1500)
        vpnInterface = builder.establish() ?: return
        active = true
        TrafficStatsBus.setRunning(true)

        Thread {
            val fd = vpnInterface?.fileDescriptor ?: return@Thread
            val input = FileInputStream(fd)
            val buf = ByteArray(32767)
            while (active) {
                val len = runCatching { input.read(buf) }.getOrDefault(-1)
                if (len > 20) {
                    parseIpv4Header(buf, len)?.let { TrafficStatsBus.append(it) }
                }
            }
        }.start()
    }

    private fun stopCapture() {
        active = false
        TrafficStatsBus.setRunning(false)
        runCatching { vpnInterface?.close() }
        vpnInterface = null
    }

    override fun onDestroy() {
        stopCapture()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.rakovar.cyberos.vpn.STOP"

        fun parseIpv4Header(packet: ByteArray, length: Int): CapturedPacketMeta? {
            if (length < 20) return null
            val version = (packet[0].toInt() ushr 4) and 0x0F
            if (version != 4) return null
            val ihl = (packet[0].toInt() and 0x0F) * 4
            val protoNum = packet[9].toInt() and 0xFF
            val proto = when (protoNum) {
                6 -> "TCP"
                17 -> "UDP"
                1 -> "ICMP"
                else -> "IP($protoNum)"
            }
            val srcIp = "${packet[12].toInt() and 0xFF}.${packet[13].toInt() and 0xFF}.${packet[14].toInt() and 0xFF}.${packet[15].toInt() and 0xFF}"
            val dstIp = "${packet[16].toInt() and 0xFF}.${packet[17].toInt() and 0xFF}.${packet[18].toInt() and 0xFF}.${packet[19].toInt() and 0xFF}"
            var srcPort = 0
            var dstPort = 0
            if ((protoNum == 6 || protoNum == 17) && length >= ihl + 4) {
                srcPort = ((packet[ihl].toInt() and 0xFF) shl 8) or (packet[ihl + 1].toInt() and 0xFF)
                dstPort = ((packet[ihl + 2].toInt() and 0xFF) shl 8) or (packet[ihl + 3].toInt() and 0xFF)
            }
            return CapturedPacketMeta(
                timestampMs = System.currentTimeMillis(),
                protocol = proto,
                srcIp = srcIp,
                dstIp = dstIp,
                srcPort = srcPort,
                dstPort = dstPort,
                lengthBytes = length,
                blocked = TrafficStatsBus.blockedIps.contains(dstIp)
            )
        }

        /** Writes standard libpcap (PCAP) global header + raw IPv4 frames. */
        fun exportPcap(file: File, rawFrames: List<Pair<Long, ByteArray>>) {
            FileOutputStream(file).use { out ->
                val gh = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN)
                gh.putInt(0xa1b2c3d4.toInt())
                gh.putShort(2)
                gh.putShort(4)
                gh.putInt(0)
                gh.putInt(0)
                gh.putInt(65535)
                gh.putInt(101) // LINKTYPE_RAW (Raw IP)
                out.write(gh.array())
                for ((tsMs, frame) in rawFrames) {
                    val ph = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
                    ph.putInt((tsMs / 1000L).toInt())
                    ph.putInt(((tsMs % 1000L) * 1000L).toInt())
                    ph.putInt(frame.size)
                    ph.putInt(frame.size)
                    out.write(ph.array())
                    out.write(frame)
                }
            }
        }
    }
}
