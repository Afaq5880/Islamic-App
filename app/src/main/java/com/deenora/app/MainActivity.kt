package com.deenora.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deenora.app.data.ThemeMode
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.DeenoraRoot
import com.deenora.app.ui.theme.DeenoraTheme

/** AppCompatActivity so per-app language (English / اردو) works on every Android version. */
class MainActivity : AppCompatActivity() {

    private var ready by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !ready }
        enableEdgeToEdge()

        val container = container()
        setContent {
            val prefs by container.settings.prefs.collectAsStateWithLifecycle<UserPrefs?>(initialValue = null)
            val p = prefs
            LaunchedEffect(p != null) { if (p != null) ready = true }
            DeenoraTheme(mode = p?.theme ?: ThemeMode.SYSTEM) {
                if (p != null) DeenoraRoot(container = container, prefs = p)
            }
        }
    }
}
