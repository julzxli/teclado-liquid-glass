package io.github.tecladoliquido

import org.junit.Assert.assertEquals
import org.junit.Test

class CoreTest {
    @Test fun decodifica_texto_con_barra() =
        assertEquals(Result(Action.Insert("|"), Layer.SYMBOLS, Shift.OFF), Core.decode("I|2|0||"))
}
