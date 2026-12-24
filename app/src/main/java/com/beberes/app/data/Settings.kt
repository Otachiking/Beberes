package com.beberes.app.data

import android.content.Context
import com.beberes.app.domain.BLUR_THRESHOLD
import com.beberes.app.domain.DARK_THRESHOLD
import com.beberes.app.domain.DupScope
import com.beberes.app.domain.NEAR_DUP_MAX_DISTANCE

/** Pengaturan ambang deteksi & scope scan duplikat yang bisa disesuaikan user. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var blurThreshold: Float
        get() = prefs.getFloat("blur_threshold", BLUR_THRESHOLD.toFloat())
        set(v) = prefs.edit().putFloat("blur_threshold", v).apply()

    var darkThreshold: Float
        get() = prefs.getFloat("dark_threshold", DARK_THRESHOLD.toFloat())
        set(v) = prefs.edit().putFloat("dark_threshold", v).apply()

    var nearDupDistance: Int
        get() = prefs.getInt("near_dup_distance", NEAR_DUP_MAX_DISTANCE)
        set(v) = prefs.edit().putInt("near_dup_distance", v).apply()

    var dupScope: DupScope
        get() {
            val saved = prefs.getString("dup_scope", DupScope.ALL.name)
            return DupScope.entries.firstOrNull { it.name == saved } ?: DupScope.ALL
        }
        set(v) = prefs.edit().putString("dup_scope", v.name).apply()
}
