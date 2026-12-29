package io.github.tecladoliquido

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedbackTest {
    private val played = mutableListOf<Sound>()
    private val f = Feedback({ s, _ -> played += s }, { false })

    @Test fun volumen_cero_no_reproduce() {
        f.play(Sound.KEY, Settings()); f.play(Sound.KEY, Settings(volume = 0f))
        assertEquals(listOf(Sound.KEY), played)
    }
    @Test fun cada_tecla_su_sonido() {
        assertEquals(Sound.KEY, soundFor('a'.code))
        assertEquals(Sound.DELETE, soundFor(Codes.BACKSPACE))
        assertEquals(Sound.MODIFIER, soundFor(Codes.SHIFT))
    }
}
