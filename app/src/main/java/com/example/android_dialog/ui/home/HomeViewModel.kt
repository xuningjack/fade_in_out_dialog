package com.example.android_dialog.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.android_dialog.ui.dialog.FadeDialogEvent

class HomeViewModel : ViewModel() {
    var dialogRequested by mutableStateOf(false)
        private set

    var latestEvent by mutableStateOf<FadeDialogEvent?>(null)
        private set

    fun openDialog() {
        if (!dialogRequested) {
            dialogRequested = true
        }
    }

    fun onDialogHidden() {
        dialogRequested = false
    }

    fun onFadeEvent(event: FadeDialogEvent) {
        latestEvent = event
    }
}
