
package com.example.whosbringingwhat

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.whosbringingwhat.ui.theme.WhosBringingWhatTheme
import repository.FirebaseRepository
import models.Event
import models.Item
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WhosBringingWhatTheme {
                BringingWhatApp(repository)
            }
        }
    }
}

@Composable
fun BringingWhatApp(repository: FirebaseRepository) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var screen by remember { mutableStateOf("Sign In") }
    var name by remember { mutableStateOf("") }
    var eventInput by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    var currentEvent by remember { mutableStateOf<Event?>(null) }
    var selectedItem by remember { mutableStateOf<Item?>(null) }
    var events by remember { mutableStateOf<List<Event>>(emptyList()) }
    var items by remember { mutableStateOf<List<Item>>(emptyList()) }
    var liveError by remember { mutableStateOf("") }
    var itemsLoading by remember { mutableStateOf(false) }

    fun navigate(destination: String) {
        error = ""
        screen = destination
    }

    fun performAction(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = ""

        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Something went wrong."
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(Unit) {
        performAction {
            if (!repository.signInAnonymously()) {
                error = "Unable to connect to Firebase. Try again."
            }
        }
    }

    LaunchedEffect(currentEvent?.eventCode) {
        items = emptyList()
        liveError = ""
        itemsLoading = false

        val code = currentEvent?.eventCode

        if (!code.isNullOrBlank()) {
            itemsLoading = true

            try {
                repository.getLiveItems(code).collect { updatedItems ->
                    items = updatedItems
                    itemsLoading = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                itemsLoading = false
                liveError = "Unable to load live items. Reopen the event to retry."
            }
        }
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
                        singleLine = true,
                        enabled = !busy
                    )

                    AppButton("Continue", !busy) {
                        if (name.isBlank()) {
                            error = "Please enter your name."
                        } else {
                            performAction {
                                if (repository.signInAnonymously()) {
                                    name = name.trim()
                                    events = repository.getMyEvents()
                                    navigate("Events")
                                } else {
                                    error = "Sign-in failed. Please try again."
                                }
                            }
                        }
                    }
                }

                "Events" -> {
                    Text("Welcome, $name!")

                    if (events.isEmpty()) {
                        Text("No events yet.")
                    }

                    events.forEach { event ->
                        AppButton(event.eventName, !busy) {
                            currentEvent = event
                            navigate("Shared Item List")
                        }
                    }

                    AppButton("Create Event", !busy) {
                        eventInput = ""
                        navigate("Create Event")
                    }

                    AppButton("Join Event", !busy) {
                        inviteCode = ""
                        navigate("Join Event")
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = {
                            currentEvent = null
                            selectedItem = null
                            events = emptyList()
                            items = emptyList()
                            name = ""
                            navigate("Sign In")
                        }
                    ) {
                        Text("End Session")
                    }
                }

                "Create Event" -> {
                    OutlinedTextField(
                        value = eventInput,
                        onValueChange = { eventInput = it },
                        label = { Text("Event Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !busy
                    )

                    Text("Organizer: $name")

                    AppButton("Create Event", !busy) {
                        if (eventInput.isBlank()) {
                            error = "Please enter an event name."
                        } else {
                            performAction {
                                val code = repository.createEvent(
                                    eventInput.trim(),
                                    null
                                )

                                if (code != null) {
                                    val event = Event(
                                        eventCode = code,
                                        eventName = eventInput.trim(),
                                        hostId = FirebaseAuth.getInstance()
                                            .currentUser?.uid.orEmpty()
                                    )

                                    currentEvent = event
                                    events = events + event
                                    navigate("Shared Item List")
                                } else {
                                    error = "Unable to create event."
                                }
                            }
                        }
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = { navigate("Events") }
                    ) {
                        Text("Cancel")
                    }
                }

                "Shared Item List" -> {
                    Text(
                        text = currentEvent?.eventName.orEmpty(),
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (itemsLoading) {
                        Text("Loading items...")
                    } else if (items.isEmpty() && liveError.isBlank()) {
                        Text("No items added yet.")
                    }

                    if (liveError.isNotBlank()) {
                        Text(
                            liveError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    val groups = listOf(
                        "Still Needed" to items.filter { it.claimedBy == null },
                        "Covered" to items.filter { it.claimedBy != null }
                    )

                    groups.forEach { (heading, groupItems) ->
                        Text(
                            heading,
                            style = MaterialTheme.typography.titleMedium
                        )

                        groupItems.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        item.itemName,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text("Quantity: ${item.quantity}")

                                    Text(
                                        item.claimedBy?.let {
                                            "Claimed by $it"
                                        } ?: "Available"
                                    )

                                    if (item.claimedBy == null) {
                                        Button(
                                            enabled = !busy,
                                            onClick = {
                                                selectedItem = item
                                                navigate("Claim Item")
                                            }
                                        ) {
                                            Text("Claim Item")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AppButton("Add Item", !busy) {
                        itemName = ""
                        quantity = "1"
                        navigate("Add Item")
                    }

                    AppButton("Invite Code", !busy) {
                        navigate("Invite Code")
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = {
                            currentEvent = null
                            navigate("Events")
                        }
                    ) {
                        Text("Back to Events")
                    }
                }

                "Add Item" -> {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !busy
                    )

                    OutlinedTextField(
                        value = quantity,
                        onValueChange = {
                            quantity = it
                        },
                        label = { Text("Quantity") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !busy
                    )

                    AppButton("Add Item", !busy) {
                        val amount = parseItemQuantity(quantity)

                        if (itemName.isBlank()) {
                            error = "Please enter an item."
                        } else if (amount == null || amount < 1) {
                            error = "Enter a whole-number quantity of at least 1."
                        } else {
                            performAction {
                                val code = currentEvent?.eventCode.orEmpty()

                                val success = repository.addItem(
                                    code,
                                    itemName.trim(),
                                    amount
                                )

                                if (success) {
                                    itemName = ""
                                    navigate("Shared Item List")
                                } else {
                                    error = "Unable to add item."
                                }
                            }
                        }
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = { navigate("Shared Item List") }
                    ) {
                        Text("Cancel")
                    }
                }

                "Claim Item" -> {
                    Text("Item: ${selectedItem?.itemName.orEmpty()}")
                    Text("Claiming as: $name")

                    AppButton("Confirm Claim", !busy) {
                        val item = selectedItem

                        if (item == null || item.itemId.isBlank()) {
                            error = "This item is unavailable."
                        } else {
                            performAction {
                                val success = repository.claimItem(
                                    currentEvent?.eventCode.orEmpty(),
                                    item.itemId,
                                    name
                                )

                                if (success) {
                                    selectedItem = null
                                    navigate("Shared Item List")
                                } else {
                                    error = "Unable to claim item. It may already be claimed."
                                }
                            }
                        }
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = { navigate("Shared Item List") }
                    ) {
                        Text("Cancel")
                    }
                }

                "Invite Code" -> {
                    val code = currentEvent?.eventCode.orEmpty()
                    Text("Share this code with your guests.")

                    Text(
                        text = code,
                        style = MaterialTheme.typography.displayMedium
                    )

                    AppButton("Copy code", !busy && code.isNotBlank()) {
                        error = ""
                        val copied = try {
                            val clipboard = context.getSystemService(
                                ClipboardManager::class.java
                            )
                            if (clipboard == null) {
                                false
                            } else {
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("Event invite code", code)
                                )
                                true
                            }
                        } catch (_: Exception) {
                            false
                        }

                        if (!copied) {
                            error = "Unable to copy. The code is still shown above."
                        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                            Toast.makeText(
                                context,
                                "Invite code copied.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    AppButton("Back to Event", !busy) {
                        navigate("Shared Item List")
                    }
                }

                "Join Event" -> {
                    Text("Enter the six-character invite code.")

                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = {
                            inviteCode = it
                        },
                        label = { Text("Invite Code") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !busy
                    )

                    AppButton("Join Event", !busy) {
                        val code = normalizeInviteCode(inviteCode)
                        if (code == null) {
                            error = "Enter six letters or numbers."
                        } else {
                            performAction {
                                val event = repository.joinEvent(code)

                                if (event != null) {
                                    currentEvent = event

                                    if (events.none {
                                            it.eventCode == event.eventCode
                                        }) {
                                        events = events + event
                                    }

                                    navigate("Shared Item List")
                                } else {
                                    error = "Unable to join event. Check the code and connection."
                                }
                            }
                        }
                    }

                    TextButton(
                        enabled = !busy,
                        onClick = { navigate("Events") }
                    ) {
                        Text("Cancel")
                    }
                }
            }

            if (busy) {
                CircularProgressIndicator()
                Text("Please wait...")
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
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(label)
    }
}
