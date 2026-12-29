package com.forsir.notenest.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PinHasher {
    fun create(pin: CharArray): String {
        require(pin.size == 4 || pin.size == 6) { "PIN must be 4 or 6 digits." }
        require(pin.all { it.isDigit() }) { "PIN must contain digits only." }
        val salt=ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash=derive(pin,salt)
        return Base64.encodeToString(salt,Base64.NO_WRAP)+":"+Base64.encodeToString(hash,Base64.NO_WRAP)
    }
    fun verify(pin: CharArray, stored: String): Boolean {
        val parts=stored.split(":")
        if(parts.size!=2) return false
        return try {
            val salt=Base64.decode(parts[0],Base64.NO_WRAP)
            val expected=Base64.decode(parts[1],Base64.NO_WRAP)
            MessageDigest.isEqual(expected,derive(pin,salt))
        } catch (_: Exception) { false }
    }
    private fun derive(pin:CharArray,salt:ByteArray):ByteArray {
        val spec=PBEKeySpec(pin,salt,100_000,256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
}
