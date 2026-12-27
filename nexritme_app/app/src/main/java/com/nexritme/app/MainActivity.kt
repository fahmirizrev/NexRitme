package com.nexritme.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nexritme.app.ui.shell.TrainerScreen
import com.nexritme.app.ui.theme.NexRitmeTheme
import com.nexritme.app.ui.theme.ThemePrefs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var themeName by remember { mutableStateOf(ThemePrefs.load(this)) }
            NexRitmeTheme(themeName = themeName) {
                TrainerScreen(
                    themeName = themeName,
                    onThemeChange = { name ->
                        themeName = name
                        ThemePrefs.save(this, name)
                    }
                )
            }
        }
    }
}
