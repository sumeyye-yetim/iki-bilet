package com.sumeyyeyetim.ikibilet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sumeyyeyetim.ikibilet.ui.setup.SetupScreen
import com.sumeyyeyetim.ikibilet.ui.theme.IkiBiletTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IkiBiletTheme {
                SetupScreen()
            }
        }
    }
}