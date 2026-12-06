package com.nammahub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nammahub.app.ui.RootApp
import com.nammahub.app.privacy.ConsentManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ConsentManager.requestUpdate(this)
        setContent {
            RootApp()
        }
    }
}
