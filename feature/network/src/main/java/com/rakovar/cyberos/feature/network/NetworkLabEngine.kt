package com.rakovar.cyberos.feature.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.*
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import java.security.cert.X509Certificate

data class SubnetInfo(
    val cidr: String,
    val networkAddress: String,
    val broadcastAddress: String,
    val firstHost: String,
    val lastHost: String,
    val usableHosts: Long
)

data class TlsCertSummary(
    val host: String,
    val subject: String,
    val issuer: String,
    val protocol: String,
    val cipherSuite: String,
    val validUntil: String
)

class NetworkLabEngine {

    suspend fun pingHost(host: String, timeoutMs: Int = 2000): Pair<Boolean, Long> = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val ok = runCatching { InetAddress.getByName(host).isReachable(timeoutMs) }.getOrDefault(false)
        ok to (System.currentTimeMillis() - start)
    }

    suspend fun probeTcpPorts(host: String, ports: List<Int>, timeoutMs: Int = 600): Map<Int, Boolean> =
        withContext(Dispatchers.IO) {
            // Bounded rate-limited authorized port probe (max 64 ports per batch)
            val safePorts = ports.take(64)
            val result = linkedMapOf<Int, Boolean>()
            for (port in safePorts) {
                val open = runCatching {
                    Socket().use { s ->
                        s.connect(InetSocketAddress(host, port), timeoutMs)
                        true
                    }
                }.getOrDefault(false)
                result[port] = open
            }
            result
        }

    suspend fun resolveDns(host: String): List<String> = withContext(Dispatchers.IO) {
        runCatching { InetAddress.getAllByName(host).mapNotNull { it.hostAddress } }.getOrDefault(emptyList())
    }

    suspend fun inspectTlsCertificate(host: String, port: Int = 443): Result<TlsCertSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
                (factory.createSocket(host, port) as SSLSocket).use { socket ->
                    socket.soTimeout = 4000
                    socket.startHandshake()
                    val session = socket.session
                    val cert = session.peerCertificates.firstOrNull() as? X509Certificate
                        ?: error("Сертификат X.509 не получен")
                    TlsCertSummary(
                        host = host,
                        subject = cert.subjectX500Principal.name,
                        issuer = cert.issuerX500Principal.name,
                        protocol = session.protocol,
                        cipherSuite = session.cipherSuite,
                        validUntil = cert.notAfter.toString()
                    )
                }
            }
        }

    suspend fun sendWakeOnLan(macAddress: String, broadcastIp: String = "255.255.255.255", port: Int = 9): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val hex = macAddress.replace(":", "").replace("-", "").trim()
                require(hex.length == 12) { "Некорректный MAC-адрес" }
                val macBytes = ByteArray(6) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
                val packet = ByteArray(6 + 16 * 6)
                for (i in 0 until 6) packet[i] = 0xFF.toByte()
                for (i in 0 until 16) System.arraycopy(macBytes, 0, packet, 6 + i * 6, 6)
                DatagramSocket().use { sock ->
                    sock.broadcast = true
                    val dp = DatagramPacket(packet, packet.size, InetAddress.getByName(broadcastIp), port)
                    sock.send(dp)
                }
            }
        }

    fun calculateSubnet(ipv4: String, prefix: Int): SubnetInfo {
        require(prefix in 1..30) { "Поддерживаются префиксы /1../30" }
        val octets = ipv4.split(".").map { it.toInt() }
        require(octets.size == 4 && octets.all { it in 0..255 }) { "Некорректный IPv4" }
        val ipInt = (octets[0].toLong() shl 24) or (octets[1].toLong() shl 16) or (octets[2].toLong() shl 8) or octets[3].toLong()
        val mask = (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        val net = ipInt and mask
        val bcast = net or (mask.inv() and 0xFFFFFFFFL)
        fun fmt(v: Long) = "${(v shr 24) and 255}.${(v shr 16) and 255}.${(v shr 8) and 255}.${v and 255}"
        return SubnetInfo(
            cidr = "${fmt(net)}/$prefix",
            networkAddress = fmt(net),
            broadcastAddress = fmt(bcast),
            firstHost = fmt(net + 1),
            lastHost = fmt(bcast - 1),
            usableHosts = (bcast - net - 1).coerceAtLeast(0)
        )
    }
}
