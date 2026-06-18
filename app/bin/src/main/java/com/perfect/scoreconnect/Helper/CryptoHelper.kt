package com.perfect.scoreconnect.Helper

import android.content.Context
import android.util.Base64
import android.util.Log
import java.nio.charset.Charset
import java.security.spec.KeySpec
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class CryptoHelper(context: Context) {

    val TAG: String = "CryptoHelper"
    // Use your existing SharedPreferences
    val FK_CustomerSP = context.getSharedPreferences(Config.SHARED_PREF2,0)
 //   private val encryptionKey: String = tokenSP.getString("Token", "YourStrongKey123")!!
    private val FK_Customer: String = FK_CustomerSP.getString("FK_Customer", "")!!
    val formattedDate = DateUtils.getCurrentDate(DateUtils.Companion.DateFormatMode.FORMAT_3)
    private val encryptionKey1: String = "YourStrongKey123"
    private val encryptionKey: String = formattedDate+FK_Customer

    private val salt = byteArrayOf(
        0x49, 0x76, 0x61, 0x6e, 0x20, 0x4d, 0x65, 0x64,
        0x76, 0x65, 0x64, 0x65, 0x76
    )

    private fun deriveKeyAndIv(): Pair<ByteArray, ByteArray> {
        Log.e(TAG,"1313112111   encryptionKey  : "+encryptionKey)
        Log.e(TAG,"1313112111   formattedDate  : "+formattedDate)
        Log.e(TAG,"1313112111   FK_Customer    : "+FK_Customer)
        Log.e(TAG,"1313112111   encryptionKey1 : "+encryptionKey1)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        val spec: KeySpec = PBEKeySpec(encryptionKey.toCharArray(), salt, 1000, 48 * 8)
        val tmp = factory.generateSecret(spec).encoded
        val key = tmp.copyOfRange(0, 32) // AES-256 key
        val iv = tmp.copyOfRange(32, 48) // 16 bytes IV
        return Pair(key, iv)
    }

    fun encrypt(plainText: String): String {
        val (keyBytes, ivBytes) = deriveKeyAndIv()
        val secretKey = SecretKeySpec(keyBytes, "AES")
        val ivSpec = IvParameterSpec(ivBytes)

        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)

        val encrypted = cipher.doFinal(plainText.toByteArray(Charset.forName("UTF-16LE")))
        return Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

//    fun decrypt(encryptedText: String): String {
//        val (keyBytes, ivBytes) = deriveKeyAndIv()
//        val secretKey = SecretKeySpec(keyBytes, "AES")
//        val ivSpec = IvParameterSpec(ivBytes)
//
//        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
//        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
//
//        val decodedBytes = Base64.decode(encryptedText, Base64.NO_WRAP)
//        return String(cipher.doFinal(decodedBytes), Charset.forName("UTF-16LE"))
//    }

    fun decrypt(encryptedText: String): String {

        val (keyBytes, ivBytes) = deriveKeyAndIv()
        val secretKey = SecretKeySpec(keyBytes, "AES")
        val ivSpec = IvParameterSpec(ivBytes)

        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)

        val decodedBytes = Base64.decode(encryptedText, Base64.NO_WRAP)
        return String(cipher.doFinal(decodedBytes), Charsets.UTF_16LE)
    }

}
