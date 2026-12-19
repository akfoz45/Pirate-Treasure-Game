package com.korsanhazinesi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.korsanhazinesi.ui.GameScreen
import com.korsanhazinesi.ui.theme.KorsanHazinesiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KorsanHazinesiTheme {
                GameScreen()
            }
        }
    }
}