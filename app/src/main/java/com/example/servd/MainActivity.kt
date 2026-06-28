package com.example.servd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.servd.ui.navigation.ServdNavGraph
import com.example.servd.ui.theme.ServdTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            ServdTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ServdNavGraph()
                }
            }
        }
    }
}
