package io.github.tecladoliquido

import io.github.tecladoliquido.ui.*
import org.junit.Assert.assertEquals
import org.junit.Test

class GlassTest {
    @Test fun nivel_por_version() = assertEquals(
        listOf(GlassLevel.FULL, GlassLevel.BLUR, GlassLevel.FLAT), listOf(33, 31, 26).map(::glassLevel))
}
