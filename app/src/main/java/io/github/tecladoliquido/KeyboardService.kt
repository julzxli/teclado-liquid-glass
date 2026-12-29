package io.github.tecladoliquido

import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.tecladoliquido.settings.SettingsStore
import io.github.tecladoliquido.ui.KeyboardState
import io.github.tecladoliquido.ui.KeyboardView

class KeyboardService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val saved = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry get() = saved.savedStateRegistry

    private var ui by mutableStateOf(KeyboardState())
    private var settings by mutableStateOf(Settings())
    private var shownCount by mutableStateOf(0)
    private val controller = InputController({ currentInputConnection }, { currentInputEditorInfo })

    private lateinit var pool: SoundPool
    private var sounds = emptyMap<Sound, Int>()
    private lateinit var feedback: Feedback

    override fun onCreate() {
        super.onCreate()
        saved.performRestore(null)
        registry.currentState = Lifecycle.State.CREATED
        pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build(),
        ).build()
        sounds = mapOf(
            Sound.KEY to pool.load(this, R.raw.key, 1),
            Sound.DELETE to pool.load(this, R.raw.delete, 1),
            Sound.MODIFIER to pool.load(this, R.raw.modifier, 1),
        )
        val audio = getSystemService(AudioManager::class.java)
        feedback = Feedback(
            { sound, volume -> pool.play(sounds.getValue(sound), volume, volume, 1, 0, 1f) },
            { audio.ringerMode != AudioManager.RINGER_MODE_NORMAL },
        )
    }

    override fun onCreateInputView(): View {
        val view = ComposeView(this)
        window.window!!.decorView.let {
            it.setViewTreeLifecycleOwner(this)
            it.setViewTreeSavedStateRegistryOwner(this)
        }
        view.setContent {
            KeyboardView(ui, settings, ::onKey, Core::accents, ::onAccent, shownCount)
        }
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        registry.currentState = Lifecycle.State.RESUMED
        settings = SettingsStore(this).load()
        val layer = controller.startLayer()
        Core.reset(layer)
        ui = KeyboardState(
            layer = layer, rows = Core.rows(layer), enterLabel = controller.enterLabel(),
            password = controller.isPassword(), hasMic = voiceInputId() != null,
        )
        updateCaps()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        shownCount++
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        registry.currentState = Lifecycle.State.CREATED
    }

    override fun onUpdateSelection(oldStart: Int, oldEnd: Int, newStart: Int, newEnd: Int, cStart: Int, cEnd: Int) {
        super.onUpdateSelection(oldStart, oldEnd, newStart, newEnd, cStart, cEnd)
        if (isInputViewShown) updateCaps()
    }

    override fun onDestroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        pool.release()
        super.onDestroy()
    }

    private fun updateCaps() {
        val before = if (controller.autoCapAllowed()) {
            currentInputConnection?.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        } else {
            "-" // never a sentence start
        }
        ui = ui.copy(shift = Core.autoCap(before))
    }

    private fun onKey(code: Int) {
        feedback.play(soundFor(code), settings)
        if (settings.vibration) window.window?.decorView?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        when (code) {
            Codes.EMOJI -> nextKeyboard()
            Codes.MIC -> voiceInput()
            else -> {
                val r = Core.press(code, SystemClock.uptimeMillis())
                controller.apply(r.action)
                ui = ui.copy(layer = r.layer, shift = r.shift, rows = if (r.layer != ui.layer) Core.rows(r.layer) else ui.rows)
                if (r.action is Action.Insert || r.action == Action.Delete) updateCaps()
            }
        }
    }

    private fun onAccent(text: String) {
        controller.apply(Action.Delete)
        controller.apply(Action.Insert(text))
        updateCaps()
    }

    private fun nextKeyboard() {
        val switched = Build.VERSION.SDK_INT >= 28 && switchToNextInputMethod(false)
        if (!switched) getSystemService(InputMethodManager::class.java).showInputMethodPicker()
    }

    private fun voiceInputId(): String? {
        if (Build.VERSION.SDK_INT < 28) return null
        val imm = getSystemService(InputMethodManager::class.java)
        return imm.enabledInputMethodList.firstOrNull { method ->
            imm.getEnabledInputMethodSubtypeList(method, true).any { it.mode == "voice" }
        }?.id
    }

    private fun voiceInput() {
        if (Build.VERSION.SDK_INT >= 28) voiceInputId()?.let { switchInputMethod(it) }
    }
}
