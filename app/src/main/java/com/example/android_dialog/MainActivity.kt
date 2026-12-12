package com.example.android_dialog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.android_dialog.ui.home.HomeScreen
import com.example.android_dialog.ui.theme.FadeInOutDialogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FadeInOutDialogTheme {
                HomeScreen()
            }
        }
    }
}
