package io.github.tecladoliquido.settings

import android.content.Context
import io.github.tecladoliquido.*

class SettingsStore(context: Context) {
    private val p = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    fun load(): Settings {
        val d = Settings()
        return Settings(
            height = p.getFloat("height", d.height), spacing = p.getFloat("spacing", d.spacing),
            radius = p.getFloat("radius", d.radius), volume = p.getFloat("volume", d.volume),
            longPressMs = p.getInt("longPressMs", d.longPressMs),
            transparency = p.getFloat("transparency", d.transparency), blur = p.getFloat("blur", d.blur),
            refraction = p.getFloat("refraction", d.refraction), shine = p.getFloat("shine", d.shine),
            vibration = p.getBoolean("vibration", d.vibration), bubble = p.getBoolean("bubble", d.bubble),
            fixedCaps = p.getBoolean("fixedCaps", d.fixedCaps),
            style = Theme.entries.getOrElse(p.getInt("style", d.style.ordinal)) { d.style },
            mode = Mode.entries.getOrElse(p.getInt("mode", d.mode.ordinal)) { d.mode },
        ).clamped()
    }

    fun save(s: Settings) {
        val v = s.clamped()
        p.edit()
            .putFloat("height", v.height).putFloat("spacing", v.spacing).putFloat("radius", v.radius)
            .putFloat("volume", v.volume).putInt("longPressMs", v.longPressMs)
            .putFloat("transparency", v.transparency).putFloat("blur", v.blur)
            .putFloat("refraction", v.refraction).putFloat("shine", v.shine)
            .putBoolean("vibration", v.vibration).putBoolean("bubble", v.bubble).putBoolean("fixedCaps", v.fixedCaps)
            .putInt("style", v.style.ordinal).putInt("mode", v.mode.ordinal)
            .apply()
    }

    fun reset() = p.edit().clear().apply()

    private fun Settings.clamped() = copy(
        height = height.coerceIn(0.8f, 1.3f), spacing = spacing.coerceIn(0.5f, 1.5f),
        radius = radius.coerceIn(0f, 24f), volume = volume.coerceIn(0f, 1f),
        longPressMs = longPressMs.coerceIn(200, 600), transparency = transparency.coerceIn(0f, 1f),
        blur = blur.coerceIn(0f, 30f), refraction = refraction.coerceIn(0f, 40f), shine = shine.coerceIn(0f, 1f),
    )
}
