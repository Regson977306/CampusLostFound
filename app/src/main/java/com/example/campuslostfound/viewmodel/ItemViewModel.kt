
package com.example.campuslostfound.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.campuslostfound.model.DemoItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ItemViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _lostItems = MutableStateFlow<List<DemoItem>>(emptyList())
    val lostItems: StateFlow<List<DemoItem>> = _lostItems.asStateFlow()

    private val _foundItems = MutableStateFlow<List<DemoItem>>(emptyList())
    val foundItems: StateFlow<List<DemoItem>> = _foundItems.asStateFlow()

    var selectedItem by mutableStateOf<DemoItem?>(null)
        private set

    // Prevents duplicate report submissions.
    private var isSavingItem = false

    private var lostItemsListener: ListenerRegistration? = null
    private var foundItemsListener: ListenerRegistration? = null

    private val authStateListener =
        FirebaseAuth.AuthStateListener {
            fetchFirestoreItems()
        }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    private fun fetchFirestoreItems() {

        lostItemsListener?.remove()
        foundItemsListener?.remove()

        lostItemsListener = db.collection("lost_items")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) return@addSnapshotListener

                val currentUserId = auth.currentUser?.uid

                val items = snapshot.documents.mapNotNull { doc ->

                    val name = doc.getString("name")
                        ?: return@mapNotNull null

                    val userId = doc.getString("userId") ?: ""

                    DemoItem(
                        name = name,
                        location = doc.getString("location") ?: "",
                        date = doc.getString("date") ?: "",
                        description = doc.getString("description") ?: "",
                        owner = doc.getString("owner") ?: "Student",
                        contact = doc.getString("contact") ?: "",
                        isOwnedByCurrentUser =
                            userId.isNotBlank() && userId == currentUserId,
                        documentId = doc.id,
                        userId = userId,
                        collectionName = "lost_items"
                    )
                }

                _lostItems.value = items
            }

        foundItemsListener = db.collection("found_items")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) return@addSnapshotListener

                val currentUserId = auth.currentUser?.uid

                val items = snapshot.documents.mapNotNull { doc ->

                    val name = doc.getString("name")
                        ?: return@mapNotNull null

                    val userId = doc.getString("userId") ?: ""

                    DemoItem(
                        name = name,
                        location = doc.getString("location") ?: "",
                        date = doc.getString("date") ?: "",
                        description = doc.getString("description") ?: "",
                        owner = doc.getString("owner") ?: "Student",
                        contact = doc.getString("contact") ?: "",
                        isOwnedByCurrentUser =
                            userId.isNotBlank() && userId == currentUserId,
                        documentId = doc.id,
                        userId = userId,
                        collectionName = "found_items"
                    )
                }

                _foundItems.value = items
            }
    }

    fun selectItem(item: DemoItem) {
        selectedItem = item
    }

    // Add a lost item.
    fun addLostItem(
        name: String,
        description: String,
        location: String,
        date: String,
        contact: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        saveItem(
            collection = "lost_items",
            name = name,
            description = description,
            location = location,
            date = date,
            contact = contact,
            onResult = onResult
        )
    }

    // Add a found item.
    fun addFoundItem(
        name: String,
        description: String,
        location: String,
        date: String,
        contact: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        saveItem(
            collection = "found_items",
            name = name,
            description = description,
            location = location,
            date = date,
            contact = contact,
            onResult = onResult
        )
    }

    // Save an item and report the result.
    private fun saveItem(
        collection: String,
        name: String,
        description: String,
        location: String,
        date: String,
        contact: String,
        onResult: (Boolean, String?) -> Unit
    ) {

        val user = auth.currentUser

        if (user == null) {
            onResult(false, "Please log in before submitting a report.")
            return
        }

        if (isSavingItem) {
            onResult(false, "A report is already being submitted. Please wait.")
            return
        }

        isSavingItem = true

        val itemMap = hashMapOf(
            "name" to name,
            "description" to description,
            "location" to location,
            "date" to date,
            "contact" to contact,
            "owner" to (user.email ?: "Student"),
            "userId" to user.uid,
            "type" to if (collection == "lost_items") "lost" else "found",
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection(collection)
            .add(itemMap)
            .addOnSuccessListener {
                isSavingItem = false
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                isSavingItem = false

                onResult(
                    false,
                    exception.localizedMessage
                        ?: "Could not submit your report. Please try again."
                )
            }
    }

    // Update an existing report.
    fun updateItem(
        oldItem: DemoItem,
        newName: String,
        newDescription: String,
        newLocation: String,
        newDate: String,
        newContact: String = oldItem.contact,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {

        val currentUserId = auth.currentUser?.uid

        if (
            currentUserId == null ||
            oldItem.userId != currentUserId ||
            oldItem.documentId.isBlank() ||
            oldItem.collectionName !in listOf("lost_items", "found_items")
        ) {
            onResult(false, "You are not authorized to edit this report.")
            return
        }

        val updates = mapOf(
            "name" to newName,
            "description" to newDescription,
            "location" to newLocation,
            "date" to newDate,
            "contact" to newContact
        )

        db.collection(oldItem.collectionName)
            .document(oldItem.documentId)
            .update(updates)
            .addOnSuccessListener {

                if (selectedItem?.documentId == oldItem.documentId) {
                    selectedItem = oldItem.copy(
                        name = newName,
                        description = newDescription,
                        location = newLocation,
                        date = newDate,
                        contact = newContact
                    )
                }

                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(
                    false,
                    exception.localizedMessage ?: "Could not update the report."
                )
            }
    }

    // Delete an existing report.
    fun deleteItem(
        item: DemoItem,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {

        val currentUserId = auth.currentUser?.uid

        if (
            currentUserId == null ||
            item.userId != currentUserId ||
            item.documentId.isBlank() ||
            item.collectionName !in listOf("lost_items", "found_items")
        ) {
            onResult(false, "You are not authorized to delete this report.")
            return
        }

        db.collection(item.collectionName)
            .document(item.documentId)
            .delete()
            .addOnSuccessListener {

                if (selectedItem?.documentId == item.documentId) {
                    selectedItem = null
                }

                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(
                    false,
                    exception.localizedMessage ?: "Could not delete the report."
                )
            }
    }

    override fun onCleared() {
        super.onCleared()

        auth.removeAuthStateListener(authStateListener)

        lostItemsListener?.remove()
        foundItemsListener?.remove()
    }
}

