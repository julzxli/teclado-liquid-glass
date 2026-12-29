package io.github.tecladoliquido

enum class Theme { CLASSIC, GLASS }
enum class Mode { LIGHT, DARK, AUTO }
data class Settings(
    val height: Float = 1f, val spacing: Float = 1f, val radius: Float = 5f,
    val volume: Float = 0.5f, val longPressMs: Int = 350,
    val transparency: Float = 0.35f, val blur: Float = 8f, val refraction: Float = 16f, val shine: Float = 0.5f,
    val vibration: Boolean = true, val bubble: Boolean = true, val fixedCaps: Boolean = true,
    val style: Theme = Theme.CLASSIC, val mode: Mode = Mode.AUTO,
)

object Codes {
    const val SHIFT = -1; const val BACKSPACE = -2; const val SPACE = -3; const val ENTER = -4
    const val NUMBERS = -5; const val SYMBOLS = -6; const val LETTERS = -7
    const val EMOJI = -8; const val MIC = -9
}
