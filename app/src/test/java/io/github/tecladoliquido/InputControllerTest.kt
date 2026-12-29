package io.github.tecladoliquido

import android.text.InputType
import android.text.Selection
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InputControllerTest {
    private class Conn : BaseInputConnection(View(RuntimeEnvironment.getApplication()), true) {
        var performed: Int? = null
        override fun performEditorAction(actionCode: Int): Boolean { performed = actionCode; return true }
        val text get() = editable.toString()
    }
    private val conn = Conn()
    private val info = EditorInfo()
    private val c = InputController({ conn }, { info })

    @Test fun borrar_con_seleccion_elimina_seleccion() {
        conn.commitText("hola", 1); Selection.setSelection(conn.editable, 1, 3)
        c.apply(Action.Delete); assertEquals("ha", conn.text)
    }
    @Test fun borrar_emoji_elimina_un_grafema() {
        conn.commitText("a👨‍👩‍👧", 1); c.apply(Action.Delete); assertEquals("a", conn.text)
    }
    @Test fun numero_abre_capa_numeros() {
        info.inputType = InputType.TYPE_CLASS_NUMBER; assertEquals(Layer.NUMBERS, c.startLayer())
    }
    @Test fun intro_en_busqueda_ejecuta_accion_search() {
        info.imeOptions = EditorInfo.IME_ACTION_SEARCH
        c.apply(Action.Enter)
        assertEquals(EditorInfo.IME_ACTION_SEARCH, conn.performed); assertEquals("buscar", c.enterLabel())
    }
    @Test fun mayuscula_automatica_solo_si_el_campo_la_pide() {
        info.inputType = 0; assertFalse(c.autoCapAllowed())
        info.inputType = InputType.TYPE_CLASS_TEXT; assertFalse(c.autoCapAllowed())
        info.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        assertTrue(c.autoCapAllowed())
    }
    @Test fun contrasena_detectada() {
        info.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        assertTrue(c.isPassword()); assertFalse(c.autoCapAllowed())
    }
}
