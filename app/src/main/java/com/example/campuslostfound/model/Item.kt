package com.example.campuslostfound.model

data class DemoItem(
    val name: String,
    val location: String,
    val date: String,
    val description: String,
    val owner: String = "Student User",
    val contact: String = "0991234567",
    val isOwnedByCurrentUser: Boolean = true,

    // Firebase information
    val documentId: String = "",
    val userId: String = "",
    val collectionName: String = ""
)