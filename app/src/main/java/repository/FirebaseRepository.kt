package repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import models.Event
import models.Item
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/*
Engine for all Firebase operations.

Use this repository in ViewModels.
The getLiveItems function returns a flow so it can be collected and the UI will automatically update
The rest of the functions are suspend functions, they must be called inside the coroutine scope
 */

class FirebaseRepository {
    private val database = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    //Firestore collection names (kept here to prevent typos across the app)
    private val eventsCollection = "events"
    private val itemsCollection = "items"

    /*
    Signs the user in anonymously if they are not already
    Call this  on the app launch
     */
    suspend fun signInAnonymously(): Boolean {
        return try {
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    /*
    Generates 6-character alphanumeric code.
    Excludes confusing characters like O,0,I,1
     */
    private fun generateEventCode(): String {
        val allowedChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6)
            .map { allowedChars[Random.nextInt(allowedChars.length)]}
            .joinToString("")
    }

    /*
    Creates a new event and saves it to Firestore.
    return the 6-char event code if successful, or null if it fails
     */
    suspend fun createEvent(eventName: String, eventDate: String?): String? {
        val currentUser = auth.currentUser ?: return null
        val code = generateEventCode()

        val newEvent = Event(
            eventCode = code,
            eventName = eventName,
            eventDate = eventDate,
            hostId = currentUser.uid
        )

        return try {
            //Save to Firestore using the generated code as the Document ID
            database.collection(eventsCollection).document(code).set(newEvent).await()
            code
        } catch (e: Exception){
            null
        }
    }

    /*
    Joins an existing event by code
    Normalizes input to match the database format
    return the event object if found, or null if the code is invalid
     */
    suspend fun  joinEvent(inputCode: String): Event? {
        val normalizedCode = inputCode.trim().uppercase()

        return try {
            val snapshot = database.collection(eventsCollection)
                .document(normalizedCode)
                .get()
                .await()

            if (snapshot.exists()) {
                snapshot.toObject(Event::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /*
    Adds a new item to a specific events subcollection.
    return True if successful, false if it fails
     */
    suspend fun addItem(eventCode: String, itemName: String, quantity: Int): Boolean {
        val newItem = Item(
            itemName = itemName,
            quantity = quantity,
            claimedBy = null //Default to unclaimed
        )

        return try {
            database.collection(eventsCollection)
                .document(eventCode)
                .collection(itemsCollection)
                .add(newItem)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /*
    LIVE SYNC FUNCTION
    Listens for realtime updates to the items in an event
     */

    fun getLiveItems(eventCode: String): Flow<List<Item>> = callbackFlow {
        val listener = database.collection(eventsCollection)
            .document(eventCode)
            .collection(itemsCollection)
            .addSnapshotListener { snapshot, error ->
                 if (error != null) {
                     close(error)
                     return@addSnapshotListener
                 }

                if (snapshot != null) {
                    val items = snapshot.toObjects(Item::class.java)
                    trySend(items) // Send updated list to the flow
                }
            }
        //Clean up the listener when the UI stops observing
        awaitClose { listener.remove() }
    }

    /*
    Claims an item using a Firestore Transaction to prevent race conditions
    If two people "Claim" at the same time only the first one succeeds
     */
    suspend fun claimItem(eventCode: String, itemId: String, guestName: String): Boolean {
        return try{
            val itemReference = database.collection(eventsCollection)
                .document(eventCode)
                .collection(itemsCollection)
                .document(itemId)

            database.runTransaction { transaction ->
                val snapshot = transaction.get(itemReference)
                val currentClaim = snapshot.getString("claimedBy")

                if (currentClaim != null) {
                    throw Exception("Item already claimed by $currentClaim")
                }

                transaction.update(itemReference, "claimedBy", guestName)
                true
            }.await()
            true
        } catch (e: Exception){
            false
        }
    }

    //Removes a claim from an item
    suspend fun unclaimItem(eventCode: String, itemId: String): Boolean {
        return try {
            database.collection(eventsCollection)
                .document(eventCode)
                .collection(itemsCollection)
                .document(itemId)
                .update("claimedBy", null)
                .await()
            true
        } catch (e: Exception){
            false
        }
    }

    //Gets all events created by the current user (Host)
    suspend fun getMyEvents(): List<Event> {
        val currentUser = auth.currentUser ?: return emptyList()
        return try {
            val snapshot = database.collection(eventsCollection)
                .whereEqualTo("hostId", currentUser.uid)
                .get()
                .await()
            snapshot.toObjects(Event::class.java)
        } catch (e: Exception){
            emptyList()
        }
    }

    //Deletes a single item from an event.
    suspend fun deleteItem(eventCode: String, itemId: String): Boolean {
        return try {
            database.collection(eventsCollection)
                .document(eventCode)
                .collection(itemsCollection)
                .document(itemId)
                .delete()
                .await()
            true
        } catch (e: Exception){
            false
        }
    }

    //Deletes an entire event
    suspend fun deleteEvent(eventCode: String): Boolean {
        return try {
            database.collection(eventsCollection)
                .document(eventCode)
                .delete()
                .await()
            true
        } catch (e: Exception){
            false
        }
    }

}
