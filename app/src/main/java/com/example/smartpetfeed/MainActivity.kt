package com.example.smartpetfeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.smartpetfeed.ui.navigation.AppNavigation
import com.example.smartpetfeed.ui.theme.SmartPetFeedTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartPetFeedTheme {
                AppNavigation()
            }
        }
    }
}