package io.github.tecladoliquido

import android.icu.text.BreakIterator
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection

class InputController(private val ic: () -> InputConnection?, private val info: () -> EditorInfo?) {
    fun apply(action: Action) {
        val c = ic() ?: return
        when (action) {
            is Action.Insert -> c.commitText(action.text, 1)
            Action.Delete -> delete(c)
            Action.Enter -> enter(c)
            Action.None -> {}
        }
    }

    private fun delete(c: InputConnection) {
        if (!c.getSelectedText(0).isNullOrEmpty()) {
            c.commitText("", 1)
            return
        }
        val before = c.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        if (before.isEmpty()) {
            // Fields that expose no text (terminals) still understand the key.
            c.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
            c.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
            return
        }
        val it = BreakIterator.getCharacterInstance()
        it.setText(before)
        it.last()
        c.deleteSurroundingText(before.length - it.previous(), 0)
    }

    private fun editorAction(): Int? {
        val options = info()?.imeOptions ?: return null
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return null
        val action = options and EditorInfo.IME_MASK_ACTION
        return action.takeIf { it != EditorInfo.IME_ACTION_NONE && it != EditorInfo.IME_ACTION_UNSPECIFIED }
    }

    private fun enter(c: InputConnection) {
        val action = editorAction()
        if (action != null) c.performEditorAction(action) else c.commitText("\n", 1)
    }

    private val type get() = info()?.inputType ?: 0
    private val typeClass get() = type and InputType.TYPE_MASK_CLASS
    private val variation get() = type and InputType.TYPE_MASK_VARIATION

    fun isPassword(): Boolean = when (typeClass) {
        InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        else -> false
    }

    fun startLayer(): Layer = when (typeClass) {
        InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_DATETIME -> Layer.NUMBERS
        else -> Layer.LETTERS
    }

    fun enterLabel(): String = when (editorAction()) {
        EditorInfo.IME_ACTION_SEARCH -> "buscar"
        EditorInfo.IME_ACTION_SEND -> "enviar"
        EditorInfo.IME_ACTION_GO -> "ir"
        else -> "intro"
    }

    fun autoCapAllowed(): Boolean {
        if (isPassword()) return false
        if (typeClass != InputType.TYPE_CLASS_TEXT) return false
        val caps = InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS or
            InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        if (type and caps == 0) return false
        return variation != InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS &&
            variation != InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS &&
            variation != InputType.TYPE_TEXT_VARIATION_URI
    }
}
