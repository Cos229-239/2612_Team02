package models

import com.google.firebase.firestore.DocumentId

/*
 Represents an item to bring

 if claimedBy is null, the UI should put in the "Still Needed" list
 if claimedBy has a name "John"  the UI should put in "Covered" list
 */

data class Item (
    @DocumentId
    var itemId: String = "",
    val itemName: String = "",
    val quantity: Int = 1,
    val claimedBy: String? = null
)