package io.github.tecladoliquido

enum class Sound { KEY, DELETE, MODIFIER }

fun soundFor(code: Int): Sound = when {
    code == Codes.BACKSPACE -> Sound.DELETE
    code < 0 -> Sound.MODIFIER
    else -> Sound.KEY
}

class Feedback(private val player: (Sound, Float) -> Unit, private val silent: () -> Boolean) {
    fun play(kind: Sound, settings: Settings) {
        if (settings.volume > 0f && !silent()) player(kind, settings.volume)
    }
}
