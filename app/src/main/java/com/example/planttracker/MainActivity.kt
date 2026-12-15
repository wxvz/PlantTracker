package com.example.planttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.planttracker.ui.PlantTrackerApp
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** The only activity in the app. It sets the theme and shows the navigation. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantTrackerTheme {
                PlantTrackerApp()
            }
        }
    }
}
