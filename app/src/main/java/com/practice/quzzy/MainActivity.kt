package com.practice.quzzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.core.common.AppPreferences
import com.practice.quzzy.presentation.navigation.QuzzyNavHost
import com.practice.quzzy.ui.theme.QuzzyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appPreferences: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by appPreferences.themeMode.collectAsStateWithLifecycle()
            val dynamicColorEnabled by appPreferences.dynamicColorEnabled.collectAsStateWithLifecycle()
            QuzzyTheme(
                themeMode = themeMode,
                dynamicColorEnabled = dynamicColorEnabled
            ) {
                QuzzyNavHost(
                    themeMode = themeMode,
                    onThemeModeSelected = appPreferences::setThemeMode,
                    dynamicColorEnabled = dynamicColorEnabled,
                    onDynamicColorChanged = appPreferences::setDynamicColorEnabled
                )
            }
        }
    }
}
