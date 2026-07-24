package com.relayoperations.dispatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.relayoperations.dispatch.ui.RelayDispatchApp
import com.relayoperations.dispatch.ui.theme.RelayDispatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.argb(0xE8, 0xF5, 0xF7, 0xFA),
                darkScrim = android.graphics.Color.argb(0xE8, 0x0C, 0x12, 0x1C),
            ),
        )
        setContent {
            RelayDispatchTheme {
                RelayDispatchApp()
            }
        }
    }
}
