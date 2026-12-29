package io.github.tecladoliquido

import io.github.tecladoliquido.ui.*
import org.junit.Assert.*
import org.junit.Test

class ReviewTest {
    @Test fun texto_en_apaisado_cabe_en_la_tecla() = assertEquals(0.9f, textScale(3f, 0.9f), 0.001f)

    @Test fun sin_acentos_en_contrasena() {
        assertEquals("", longPressOptions(true, "á"))
        assertEquals("á", longPressOptions(false, "á"))
    }

    @Test fun acentos_visibles_aunque_la_burbuja_este_apagada() =
        assertTrue(showBubble(Settings(bubble = false), false, 'a'.code, hasOptions = true))

    @Test fun otro_dedo_cancela_los_acentos_pendientes() {
        val key = KeyRect('a'.code, 0f, 0f, 1f, 1f)
        val presses = mutableMapOf(1L to Press(key, options = "á"))
        dropOptions(presses)
        assertEquals("", presses.getValue(1L).options)
    }
}
