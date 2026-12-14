package com.example.whosbringingwhat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.whosbringingwhat.ui.theme.WhosBringingWhatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhosBringingWhatTheme {
                BringingWhatApp()
            }
        }
    }
}

@Composable
fun BringingWhatApp() {
    var screen by remember { mutableStateOf("Sign In") }
    var name by remember { mutableStateOf("") }
    var eventName by remember { mutableStateOf("") }
    var eventInput by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf(-1) }
    var error by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<String>() }
    val claims = remember { mutableStateMapOf<Int, String>() }

    fun navigate(destination: String) {
        error = ""
        screen = destination
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Who's Bringing What",
                style = MaterialTheme.typography.headlineMedium
            )

            HorizontalDivider()

            Text(
                text = screen,
                style = MaterialTheme.typography.headlineSmall
            )

            when (screen) {
                "Sign In" -> {
                    Text("Welcome! Organize your events in one place.")

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Demo sign-in. Authentication is not connected yet.")

                    AppButton("Continue") {
                        if (name.isBlank()) {
                            error = "Please enter your name."
                        } else {
                            navigate("Events")
                        }
                    }
                }

                "Events" -> {
                    Text("Welcome, $name!")

                    if (eventName.isNotBlank()) {
                        AppButton(eventName) {
                            navigate("Shared Item List")
                        }
                    } else {
                        Text("No events yet.")
                    }

                    AppButton("Create Event") {
                        eventInput = ""
                        navigate("Create Event")
                    }

                    AppButton("Join Event") {
                        inviteCode = ""
                        navigate("Join Event")
                    }

                    TextButton(onClick = {
                        navigate("Sign In")
                    }) {
                        Text("Sign Out")
                    }
                }

                "Create Event" -> {
                    OutlinedTextField(
                        value = eventInput,
                        onValueChange = { eventInput = it },
                        label = { Text("Event Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Organizer: $name")

                    AppButton("Create Event") {
                        if (eventInput.isBlank()) {
                            error = "Please enter an event name."
                        } else {
                            eventName = eventInput.trim()
                            items.clear()
                            claims.clear()
                            navigate("Shared Item List")
                        }
                    }

                    TextButton(onClick = {
                        navigate("Events")
                    }) {
                        Text("Cancel")
                    }
                }

                "Shared Item List" -> {
                    Text(
                        text = eventName,
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (items.isEmpty()) {
                        Text("No items added yet.")
                    }

                    items.forEachIndexed { index, item ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    item,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    claims[index]?.let {
                                        "Claimed by $it"
                                    } ?: "Available"
                                )

                                if (!claims.containsKey(index)) {
                                    Button(onClick = {
                                        selectedItem = index
                                        navigate("Claim Item")
                                    }) {
                                        Text("Claim Item")
                                    }
                                }
                            }
                        }
                    }

                    AppButton("Add Item") {
                        itemName = ""
                        navigate("Add Item")
                    }

                    AppButton("Invite Code") {
                        navigate("Invite Code")
                    }

                    TextButton(onClick = {
                        navigate("Events")
                    }) {
                        Text("Back to Events")
                    }
                }

                "Add Item" -> {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    AppButton("Add Item") {
                        if (itemName.isBlank()) {
                            error = "Please enter an item."
                        } else {
                            items.add(itemName.trim())
                            itemName = ""
                            navigate("Shared Item List")
                        }
                    }

                    TextButton(onClick = {
                        navigate("Shared Item List")
                    }) {
                        Text("Cancel")
                    }
                }

                "Claim Item" -> {
                    Text(
                        "Item: ${items.getOrNull(selectedItem) ?: ""}"
                    )

                    Text("Claiming as: $name")

                    AppButton("Confirm Claim") {
                        if (selectedItem in items.indices &&
                            !claims.containsKey(selectedItem)
                        ) {
                            claims[selectedItem] = name
                            navigate("Shared Item List")
                        } else {
                            error = "This item is unavailable."
                        }
                    }

                    TextButton(onClick = {
                        navigate("Shared Item List")
                    }) {
                        Text("Cancel")
                    }
                }

                "Invite Code" -> {
                    Text("Share this code with your guests.")

                    Text(
                        text = "ABC123",
                        style = MaterialTheme.typography.displayMedium
                    )

                    Text("Demo code only. Live invites are not connected.")

                    AppButton("Back to Event") {
                        navigate("Shared Item List")
                    }
                }

                "Join Event" -> {
                    Text("Enter the six-character invite code.")

                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = {
                            inviteCode = it.uppercase().take(6)
                        },
                        label = { Text("Invite Code") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    AppButton("Join Event") {
                        if (inviteCode != "ABC123") {
                            error = "Invalid demo invite code."
                        } else if (eventName.isBlank()) {
                            error = "Create a local demo event first."
                        } else {
                            navigate("Shared Item List")
                        }
                    }

                    Text("Demo only. Shared events require Firebase.")

                    TextButton(onClick = {
                        navigate("Events")
                    }) {
                        Text("Cancel")
                    }
                }
            }

            if (error.isNotBlank()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(label)
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    WhosBringingWhatTheme {
        BringingWhatApp()
    }
}
