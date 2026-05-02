package com.example.first_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.first_app.ui.MainScreen
import com.example.first_app.ui.theme.NyxelImageSecureTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NyxelImageSecureTheme {
                // This calls the new premium MainScreen with Argon2id + AES-256-GCM
                MainScreen()
            }
        }
    }
}
