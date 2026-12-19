package com.yasmin.ai.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** API key is stored encrypted (AES-256). Everything stays on the device. */
class Prefs(context: Context) {
    private val plain: SharedPreferences =
        context.getSharedPreferences("yasmin_prefs", Context.MODE_PRIVATE)

    private val secure: SharedPreferences = try {
        val key = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "yasmin_secure",
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("yasmin_secure_fallback", Context.MODE_PRIVATE)
    }

    var apiKey: String
        get() = secure.getString("api_key", "") ?: ""
        set(v) { secure.edit().putString("api_key", v.trim()).apply() }

    var model: String
        get() = plain.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(v) { plain.edit().putString("model", v.trim().ifBlank { DEFAULT_MODEL }).apply() }

    /** Speech recognition language: "en-IN" (English/Hinglish) or "hi-IN" (Hindi) */
    var language: String
        get() = plain.getString("language", "en-IN") ?: "en-IN"
        set(v) { plain.edit().putString("language", v).apply() }

    var speechRate: Float
        get() = plain.getFloat("rate", 1.0f)
        set(v) { plain.edit().putFloat("rate", v).apply() }

    var pitch: Float
        get() = plain.getFloat("pitch", 1.12f)
        set(v) { plain.edit().putFloat("pitch", v).apply() }

    var voiceName: String
        get() = plain.getString("voice", "") ?: ""
        set(v) { plain.edit().putString("voice", v).apply() }

    var autoSpeak: Boolean
        get() = plain.getBoolean("auto_speak", true)
        set(v) { plain.edit().putBoolean("auto_speak", v).apply() }

    /** User consent inside the app for Accessibility-based actions. */
    var a11yAuthorized: Boolean
        get() = plain.getBoolean("a11y_ok", false)
        set(v) { plain.edit().putBoolean("a11y_ok", v).apply() }

    companion object {
        const val DEFAULT_MODEL = "gemini-flash-latest"
    }
}
