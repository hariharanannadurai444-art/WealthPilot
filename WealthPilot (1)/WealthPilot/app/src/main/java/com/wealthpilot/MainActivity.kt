package com.wealthpilot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wealthpilot.ui.WealthApp
import com.wealthpilot.ui.theme.WealthPilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WealthPilotTheme {
                WealthApp()
            }
        }
    }
}
