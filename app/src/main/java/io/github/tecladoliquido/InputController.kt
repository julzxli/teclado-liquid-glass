package io.github.tecladoliquido

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection

class InputController(private val ic: () -> InputConnection?, private val info: () -> EditorInfo?) {
    fun apply(action: Action) {}
    fun isPassword(): Boolean = false
    fun startLayer(): Layer = Layer.LETTERS
    fun enterLabel(): String = ""
    fun autoCapAllowed(): Boolean = true
}
