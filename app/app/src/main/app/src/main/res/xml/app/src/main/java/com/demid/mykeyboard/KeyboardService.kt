package com.demid.mykeyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View

class KeyboardService : InputMethodService() {

    override fun onCreateInputView(): View {
        val view = KeyboardView(this)
        view.onKey = { key -> handleKey(key) }
        return view
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            "⏎" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            "␣" -> ic.commitText(" ", 1)
            else -> ic.commitText(key, 1)
        }
    }
}
