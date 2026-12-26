package com.practice.quzzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.practice.quzzy.presentation.navigation.QuzzyNavHost
import com.practice.quzzy.ui.theme.QuzzyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuzzyTheme {
                QuzzyNavHost()
            }
        }
    }
}