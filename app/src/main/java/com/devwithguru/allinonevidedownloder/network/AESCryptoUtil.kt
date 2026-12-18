package com.devwithguru.allinonevidedownloder.network

import android.util.Base64
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object AESCryptoUtil {
    private val MASTER_KEY_HEX = "fed167636a8932febfdad8428b59d6885dbc85d81ddcaf498f0b019140f7957e"

    fun encryptTargetUrl(videoUrl: String): JSONObject {
        // Parse hex to byte array
        val keyBytes = hexStringToByteArray(MASTER_KEY_HEX)
        val secretKey = SecretKeySpec(keyBytes, "AES")

        // Generate random 16-byte IV
        val ivBytes = ByteArray(16)
        SecureRandom().nextBytes(ivBytes)
        val ivSpec = IvParameterSpec(ivBytes)

        // Payload
        val payloadObj = JSONObject()
        payloadObj.put("url", videoUrl)
        payloadObj.put("unlock", true)
        val payloadStr = payloadObj.toString()

        // Encrypt
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
        val encryptedBytes = cipher.doFinal(payloadStr.toByteArray(Charsets.UTF_8))

        // Format to match CryptoJS Base64 string
        val encryptedBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)

        // Generate 'k' property
        val kStr = generateRandomString(11) + "8QXBNv5pHbzFt5QC"

        val dataObj = JSONObject()
        dataObj.put("iv", byteArrayToHexString(ivBytes))
        dataObj.put("k", kStr)
        dataObj.put("r", "BRTsfMmf3CuN")
        dataObj.put("encryptedData", encryptedBase64)
        
        val reqObj = JSONObject()
        reqObj.put("data", dataObj)

        return reqObj
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    private fun byteArrayToHexString(bytes: ByteArray): String {
        val sb = java.lang.StringBuilder()
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    private fun generateRandomString(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val sb = java.lang.StringBuilder()
        val random = SecureRandom()
        for (i in 0 until length) {
            sb.append(chars[random.nextInt(chars.length)])
        }
        return sb.toString()
    }
}
