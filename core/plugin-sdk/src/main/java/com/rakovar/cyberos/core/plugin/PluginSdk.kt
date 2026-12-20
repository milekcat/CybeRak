package com.rakovar.cyberos.core.plugin

import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

data class PluginManifest(
    val pluginId: String,
    val name: String,
    val version: String,
    val minHostApi: Int,
    val requiredPermissions: List<String>,
    val sha256Payload: String,
    val ed25519OrRsaSignatureBase64: String
)

interface RakovarPlugin {
    val manifest: PluginManifest
    fun execute(command: String, params: Map<String, String>): Result<String>
}

/**
 * Verifies cryptographic signatures of plugin manifests/database updates before registration.
 * Untrusted or unsigned code is rejected and never executed automatically.
 */
class PluginSignatureVerifier(private val trustedRsaPublicKeyDer: ByteArray) {

    fun verify(payloadBytes: ByteArray, signatureBase64: String): Boolean = runCatching {
        val keySpec = X509EncodedKeySpec(trustedRsaPublicKeyDer)
        val pubKey: PublicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec)
        val sig = Signature.getInstance("SHA256withRSA")
        sig.initVerify(pubKey)
        sig.update(payloadBytes)
        sig.verify(Base64.getDecoder().decode(signatureBase64))
    }.getOrDefault(false)
}
