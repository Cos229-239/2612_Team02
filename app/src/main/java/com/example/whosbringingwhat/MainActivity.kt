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

        // Sign in anonymously immediately on launch
        lifecycleScope.launch {
            repository.signInAnonymously()
        }

        setContent {
            WhosBringingWhatTheme {
                // We need a Scaffold to handle the edge-to-edge padding
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FirebaseSyncTestScreen(
                        modifier = Modifier.padding(innerPadding),
                        repository = repository
                    )
                }
            }
        }
    }
}

@Composable
fun FirebaseSyncTestScreen(modifier: Modifier = Modifier, repository: FirebaseRepository) {
    var testCode by remember { mutableStateOf("") }
    var liveItems by remember { mutableStateOf<List<Item>>(emptyList()) }

    Column(modifier = modifier.padding(16.dp)) {
        Text("Firebase Sync Test", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // We need a coroutine scope to call suspend functions
                // In the active app, this goes in the ViewModel, but for a test, we use a simple scope
                kotlinx.coroutines.MainScope().launch {
                    val code = repository.createEvent("Test Party", null)
                    if (code != null) {
                        testCode = code
                        repository.addItem(code, "Drinks", 1)
                        repository.addItem(code, "Plates", 2)
                    }
                }
            }
        ) {
            Text("1. Create Test Event & Add Items")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Event Code: $testCode", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (testCode.isNotEmpty()) {
                    kotlinx.coroutines.MainScope().launch {
                        // Start listening to changes in real-time
                        repository.getLiveItems(testCode).collect { items ->
                            liveItems = items
                        }
                    }
                }
            },
            enabled = testCode.isNotEmpty()
        ) {
            Text("2. Start Live Sync")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Live Items from Database:", style = MaterialTheme.typography.titleMedium)

        liveItems.forEach { item ->
            Text(
                "- ${item.itemName} (Qty: ${item.quantity}) Claimed by: ${item.claimedBy ?: "Nobody"}",
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}