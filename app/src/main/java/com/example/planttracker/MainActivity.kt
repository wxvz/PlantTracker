package com.example.planttracker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.planttracker.data.ThemeChoice
import com.example.planttracker.ui.PlantTrackerApp
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** The only activity in the app. It sets the theme and shows the navigation. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = (application as PlantTrackerApplication).settings
        setContent {
            val theme by settings.theme.collectAsState()
            val isDark = when (theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            // Keeps the clock and battery icons readable when the app and phone themes differ.
            LaunchedEffect(isDark) {
                val barStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            PlantTrackerTheme(darkTheme = isDark) {
                PlantTrackerApp(settings)
            }
        }
    }
}
