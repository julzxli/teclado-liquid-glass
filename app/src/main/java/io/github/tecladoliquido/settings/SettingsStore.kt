package io.github.tecladoliquido.settings

import android.content.Context
import io.github.tecladoliquido.Settings

class SettingsStore(context: Context) {
    fun load(): Settings = Settings()
    fun save(s: Settings) {}
    fun reset() {}
}
