package com.tooearly.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tooearly.alarm.ui.nav.NavGraph
import com.tooearly.alarm.ui.theme.TooEarlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TooEarlyTheme { NavGraph() } }
    }
}
