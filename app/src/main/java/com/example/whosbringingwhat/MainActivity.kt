package com.example.whosbringingwhat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import models.Item
import repository.FirebaseRepository
import com.example.whosbringingwhat.ui.theme.WhosBringingWhatTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Instantiate the repository
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhosBringingWhatTheme {
                // We need a Scaffold to handle the edge-to-edge padding
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Text(
                        text = "BEGIN BUILDING SCREENS HERE",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
