package com.torch.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.torch.launcher.ui.MainScreen
import com.torch.launcher.ui.theme.SfTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SfTheme(dark = false) {
                MainScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }

}
