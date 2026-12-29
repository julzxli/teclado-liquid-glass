package io.github.tecladoliquido

import io.github.tecladoliquido.settings.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsStoreTest {
    private val store = SettingsStore(RuntimeEnvironment.getApplication())

    @Test fun guarda_y_recupera() {
        val s = Settings(height = 1.2f, style = Theme.GLASS, vibration = false); store.save(s)
        assertEquals(s, store.load())
    }
    @Test fun valor_fuera_de_rango_se_limita() {
        store.save(Settings(height = 9f)); assertEquals(1.3f, store.load().height)
    }
    @Test fun restaurar_vuelve_a_defecto() {
        store.save(Settings(height = 1.2f)); assertEquals(1.2f, store.load().height)
        store.reset(); assertEquals(Settings(), store.load())
    }
}
