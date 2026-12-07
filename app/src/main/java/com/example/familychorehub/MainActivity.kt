package com.example.familychorehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.familychorehub.theme.FamilyChoreHubTheme
import com.example.familychorehub.theme.HearthBackground
import com.example.familychorehub.ui.FamilyChoreHubApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamilyChoreHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = HearthBackground
                ) {
                    FamilyChoreHubApp()
                }
            }
        }
    }
}
