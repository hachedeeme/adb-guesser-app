package com.hachedeeme.adb_guesser_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.hachedeeme.adb_guesser_app.ui.FirstCardScreen
import com.hachedeeme.adb_guesser_app.ui.theme.AdbguesserappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdbguesserappTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FirstCardScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}
