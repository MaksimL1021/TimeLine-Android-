package com.pixelplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pixelplanner.ui.navigation.PixelPlannerNavHost
import com.pixelplanner.ui.settings.ThemeController
import com.pixelplanner.ui.theme.PixelPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val themeController = ThemeController(applicationContext)
        setContent {
            // themeMode is observable state, so the theme recomposes when it changes.
            PixelPlannerTheme(themeMode = themeController.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PixelPlannerNavHost(themeController = themeController)
                }
            }
        }
    }
}
