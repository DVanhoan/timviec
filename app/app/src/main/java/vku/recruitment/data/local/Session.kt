package vku.recruitment.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import androidx.core.content.edit
import vku.recruitment.utils.Constants.Prefs

class Session(context: Context) {
    private val prefs = context.getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
    private val alias = Prefs.KEYSTORE_ALIAS

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        return (ks.getKey(alias, null) as? SecretKey)
            ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
                .apply {
                    init(
                        KeyGenParameterSpec.Builder(
                                alias,
                                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                            )
                            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                            .build()
                    )
                }
                .generateKey()
    }

    private var memoryToken: String? = null
    var rememberLogin: Boolean = true

    var token: String?
        get() =
            memoryToken
                ?: try {
                    prefs.getString(Prefs.KEY_TOKEN, null)?.let { value ->
                        val parts = value.split(SEPARATOR)
                        val cipher = Cipher.getInstance(TRANSFORMATION)
                        cipher.init(
                            Cipher.DECRYPT_MODE,
                            key(),
                            GCMParameterSpec(GCM_TAG_BITS, Base64.decode(parts[0], 0)),
                        )
                        String(cipher.doFinal(Base64.decode(parts[1], 0)))
                    }
                } catch (_: Exception) {
                    null
                }
        set(value) {
            memoryToken = value
            if (value == null || !rememberLogin) {
                prefs.edit { remove(Prefs.KEY_TOKEN) }
            } else {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, key())
                val encoded =
                    Base64.encodeToString(cipher.iv, Base64.NO_WRAP) +
                        SEPARATOR +
                        Base64.encodeToString(cipher.doFinal(value.toByteArray()), Base64.NO_WRAP)
                prefs.edit { putString(Prefs.KEY_TOKEN, encoded) }
            }
        }

    var dark: Boolean
        get() = prefs.getBoolean(Prefs.KEY_DARK, false)
        set(v) {
            prefs.edit { putBoolean(Prefs.KEY_DARK, v) }
        }

    var welcomed: Boolean
        get() = prefs.getBoolean(Prefs.KEY_WELCOMED, false)
        set(v) {
            prefs.edit { putBoolean(Prefs.KEY_WELCOMED, v) }
        }

    fun clear() {
        token = null
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
        const val SEPARATOR = ":"
    }
}
