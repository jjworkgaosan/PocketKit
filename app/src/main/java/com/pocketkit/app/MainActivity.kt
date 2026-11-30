package com.pocketkit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pocketkit.app.ui.AppNavigation
import com.pocketkit.app.ui.theme.PocketKitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PocketKitTheme {
                AppNavigation()
            }
        }
    }
}
