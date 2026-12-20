package com.rakovar.cyberos

import com.rakovar.cyberos.core.common.ConfidenceLevel
import com.rakovar.cyberos.core.common.EngineeringReport
import com.rakovar.cyberos.core.common.ModuleId
import com.rakovar.cyberos.core.security.PasswordGenerator
import com.rakovar.cyberos.core.security.TotpGenerator
import com.rakovar.cyberos.feature.network.NetworkLabEngine
import com.rakovar.cyberos.feature.remote.UniversalRemoteEngine
import com.rakovar.cyberos.feature.wifi.WiFiLabEngine
import com.rakovar.cyberos.nativebridge.RakovarNativeBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RakovarCoreUnitTests {

    @Test
    fun registryContainsAtLeast48UniqueModules() {
        assertTrue(ModuleId.entries.size >= 48)
        assertEquals(ModuleId.entries.size, ModuleId.entries.map { it.route }.toSet().size)
    }

    @Test
    fun subnetCalculatorMatchesStandardCidr() {
        val info = NetworkLabEngine().calculateSubnet("192.168.10.42", 24)
        assertEquals("192.168.10.0/24", info.cidr)
        assertEquals("192.168.10.1", info.firstHost)
        assertEquals("192.168.10.254", info.lastHost)
        assertEquals(254L, info.usableHosts)
    }

    @Test
    fun wifiFrequencyToChannelMapping() {
        assertEquals(1, WiFiLabEngine.freqToChannel(2412))
        assertEquals(6, WiFiLabEngine.freqToChannel(2437))
        assertEquals(36, WiFiLabEngine.freqToChannel(5180))
    }

    @Test
    fun necIrEncoderProducesValidFrame() {
        val frame = UniversalRemoteEngine.encodeNec32(0x20DF10EF)
        assertEquals(67, frame.size)
        assertEquals(9000, frame[0])
        assertEquals(4500, frame[1])
    }

    @Test
    fun totpRfc6238ProducesSixDigits() {
        val code = TotpGenerator.generateCode("GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ", epochSeconds = 59L)
        assertEquals(6, code.length)
        assertEquals("287082", code)
    }

    @Test
    fun passwordGeneratorAndSecretRedactionWork() {
        val pwd = PasswordGenerator.generate(24, true)
        assertEquals(24, pwd.length)
        val redacted = EngineeringReport.redactSensitive("token=supersecret123 ok")
        assertTrue(redacted.contains("[REDACTED]"))
    }

    @Test
    fun shannonEntropyBounds() {
        val zero = RakovarNativeBridge.shannonEntropy(ByteArray(64) { 0x41 })
        assertEquals(0.0, zero, 1e-6)
        val high = RakovarNativeBridge.shannonEntropy(ByteArray(256) { it.toByte() })
        assertEquals(8.0, high, 1e-6)
    }
}
