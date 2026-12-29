package io.github.tecladoliquido

enum class Sound { KEY, DELETE, MODIFIER }
fun soundFor(code: Int): Sound = Sound.KEY
class Feedback(private val player: (Sound, Float) -> Unit, private val silent: () -> Boolean) {
    fun play(kind: Sound, settings: Settings) {}
}
