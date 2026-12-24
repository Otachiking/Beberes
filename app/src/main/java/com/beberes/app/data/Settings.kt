package com.beberes.app.data

import android.content.Context
import com.beberes.app.domain.BLUR_THRESHOLD
import com.beberes.app.domain.DARK_THRESHOLD
import com.beberes.app.domain.DupScope
import com.beberes.app.domain.NEAR_DUP_MAX_DISTANCE
import com.beberes.app.ui.AppPalette
import com.beberes.app.ui.ThemeMode

/** Pengaturan tema, palet warna, ambang deteksi & scope scan duplikat. */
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

    var palette: AppPalette
        get() {
            val saved = prefs.getString("palette", AppPalette.OCEAN_INDIGO.name)
            return AppPalette.entries.firstOrNull { it.name == saved } ?: AppPalette.OCEAN_INDIGO
        }
        set(v) = prefs.edit().putString("palette", v.name).apply()

    var themeMode: ThemeMode
        get() {
            val saved = prefs.getString("theme_mode", ThemeMode.SYSTEM.name)
            return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        }
        set(v) = prefs.edit().putString("theme_mode", v.name).apply()
}
