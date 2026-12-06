package com.example.holocron

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CredentialsManager(context: Context) {

    private val prefs = context.getSharedPreferences(
        "holocron_credentials",
        Context.MODE_PRIVATE
    )

    private fun getKey(): SecretKey {

        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existingKey = keyStore.getKey(
            "HolocronKey",
            null
        ) as? SecretKey

        if (existingKey != null) {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val keySpec = KeyGenParameterSpec.Builder(
            "HolocronKey",
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .build()

        keyGenerator.init(keySpec)

        return keyGenerator.generateKey()
    }

    fun saveCredentials(email: String, password: String) {

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(Cipher.ENCRYPT_MODE, getKey())

        val encryptedPassword = cipher.doFinal(
            password.toByteArray(Charsets.UTF_8)
        )

        prefs.edit()
            .putString("email", email)
            .putString(
                "password",
                Base64.encodeToString(
                    encryptedPassword,
                    Base64.NO_WRAP
                )
            )
            .putString(
                "iv",
                Base64.encodeToString(
                    cipher.iv,
                    Base64.NO_WRAP
                )
            )
            .putBoolean("remember", true)
            .apply()
    }

    fun getEmail(): String {
        return prefs.getString("email", "") ?: ""
    }

    fun getPassword(): String {

        return try {

            val encryptedPassword =
                prefs.getString("password", null) ?: return ""

            val iv =
                prefs.getString("iv", null) ?: return ""

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")

            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(
                    128,
                    Base64.decode(iv, Base64.NO_WRAP)
                )
            )

            val decryptedPassword = cipher.doFinal(
                Base64.decode(
                    encryptedPassword,
                    Base64.NO_WRAP
                )
            )

            String(decryptedPassword, Charsets.UTF_8)

        } catch (e: Exception) {
            ""
        }
    }

    fun isRemembered(): Boolean {
        return prefs.getBoolean("remember", false)
    }

    fun clearCredentials() {
        prefs.edit().clear().apply()
    }
}