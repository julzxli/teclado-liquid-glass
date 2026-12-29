package io.github.tecladoliquido.ui

import androidx.compose.ui.graphics.Color
import io.github.tecladoliquido.Settings
import io.github.tecladoliquido.Theme

data class Palette(val panel: Color, val key: Color, val special: Color, val shadow: Color, val text: Color, val icon: Color)

fun palette(s: Settings, dark: Boolean): Palette {
    val text = if (dark) Color.White else Color.Black
    val icon = if (dark) Color(0xFFD5D7DE) else Color(0xFF50535A)
    if (s.style == Theme.GLASS) {
        val alpha = (1f - s.transparency).coerceIn(0.08f, 1f)
        val key = if (dark) Color.White.copy(alpha = alpha * 0.35f) else Color.White.copy(alpha = alpha)
        return Palette(Color.Transparent, key, key, Color.Transparent, text, icon)
    }
    return if (dark) Palette(Color(0xFF2B2B2D), Color(0xFF6B6B6E), Color(0xFF464649), Color(0xFF1A1A1B), text, icon)
    else Palette(Color(0xFFD1D3D9), Color.White, Color(0xFFABB0BA), Color(0xFF898A8D), text, icon)
}
