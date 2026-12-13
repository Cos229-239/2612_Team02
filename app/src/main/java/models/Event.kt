package models

import com.google.firebase.firestore.DocumentId

/*
Represents an Event ("Friday Game Night").

DocumentId tells Firestore to automatically map the Document ID
That will be our 6-character code to the eventCode variable.
 */

data class Event (
    @DocumentId
    var eventCode: String = "", //6-character invite code (ex "K7M2Q9")
    val eventName: String = "",
    val eventDate: String? = null,
    val hostId: String = "" //the anonymous auth ID of the Host
)