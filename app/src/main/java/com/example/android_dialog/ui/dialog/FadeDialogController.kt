package com.example.android_dialog.ui.dialog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class DialogPhase {
    Hidden,
    Entering,
    Shown,
    Exiting,
}

enum class FadeDialogEvent {
    EnterStart,
    EnterEnd,
    ExitStart,
    ExitEnd,
}

/**
 * Fade timing copied from the framework animations the original dialog loaded:
 * [android.R.anim.fade_in] and [android.R.anim.fade_out] both use
 * [android.R.integer.config_longAnimTime], which is 500ms.
 */
object DialogMotion {
    const val FADE_DURATION_MILLIS = 500
}

/**
 * Show/dismiss state machine for the fade dialog.
 *
 * Exit always wins over an in-flight enter, and the window stays up until
 * [onExitFinished] so the fade-out can finish before the dialog is removed.
 */
class FadeDialogController {
    var phase by mutableStateOf(DialogPhase.Hidden)
        private set

    fun beginEnter(): Boolean {
        if (phase != DialogPhase.Hidden) return false
        phase = DialogPhase.Entering
        return true
    }

    fun restoreShown(): Boolean {
        if (phase != DialogPhase.Hidden) return false
        phase = DialogPhase.Shown
        return true
    }

    fun requestDismiss(): Boolean {
        if (phase != DialogPhase.Entering && phase != DialogPhase.Shown) return false
        phase = DialogPhase.Exiting
        return true
    }

    fun onEnterFinished(): Boolean {
        if (phase != DialogPhase.Entering) return false
        phase = DialogPhase.Shown
        return true
    }

    fun onExitFinished(): Boolean {
        if (phase != DialogPhase.Exiting) return false
        phase = DialogPhase.Hidden
        return true
    }
}
