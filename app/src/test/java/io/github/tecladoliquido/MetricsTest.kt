package io.github.tecladoliquido

import io.github.tecladoliquido.ui.*
import org.junit.Assert.*
import org.junit.Test

class MetricsTest {
    private val rows = listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")
    private fun keys() = Metrics.keys(742f, Layer.LETTERS, Settings(), rows)
    private fun key(code: Int) = keys().first { it.code == code }

    @Test fun anchos_de_la_captura() {
        assertEquals(64f, key('q'.code).w, 0.1f)
        assertEquals(81f, key(Codes.SHIFT).w, 0.1f)
        assertEquals(359f, key(Codes.SPACE).w, 0.1f)
        assertTrue(keys().all { it.x >= 0 && it.x + it.w <= 742.1f && it.y + it.h <= 602.1f })
    }
    @Test fun mayusculas_en_las_teclas_por_defecto() =
        assertEquals("Ñ", labelFor('ñ'.code, Shift.OFF, Settings()))
    @Test fun sin_burbuja_en_contrasena() {
        assertFalse(showBubble(Settings(), true, 'a'.code))
        assertTrue(showBubble(Settings(), false, 'a'.code))
    }
    @Test fun dos_dedos_salen_en_orden() {
        val out = mutableListOf<Int>()
        val t = Touches({ keys() }) { out += it }
        val a = key('a'.code); val b = key('l'.code)
        t.down(1, a.x + 5, a.y + 5); t.down(2, b.x + 5, b.y + 5)
        assertEquals(listOf('a'.code, 'l'.code), out)
    }
}
class LandscapeTest {
    @org.junit.Test fun apaisado_no_tapa_la_pantalla() {
        val rows = listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")
        val keys = io.github.tecladoliquido.ui.Metrics.keys(2400f, Layer.LETTERS, Settings(), rows, 540f)
        org.junit.Assert.assertTrue(keys.all { it.y + it.h <= 540.1f })
    }
}
