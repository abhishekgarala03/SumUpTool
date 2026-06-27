package com.sumuptool.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import com.sumuptool.core.designsystem.theme.SumUpFontScale
import com.sumuptool.core.designsystem.theme.SumUpTheme
import com.sumuptool.domain.usecase.PreferencesRepository
import com.sumuptool.navigation.SumUpNavHost
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs: PreferencesRepository = koinInject()
            val theme by prefs.observeTheme().collectAsStateWithLifecycle("system")
            val fontScaleValue by prefs.observeFontScale().collectAsStateWithLifecycle(1.0f)

            val darkTheme = when (theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            SumUpTheme(
                darkTheme = darkTheme,
                fontScale = SumUpFontScale.fromMultiplier(fontScaleValue)
            ) {
                SumUpNavHost()
            }
        }
    }
}
