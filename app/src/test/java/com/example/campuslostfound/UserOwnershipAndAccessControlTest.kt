package com.example.campuslostfound

import com.example.campuslostfound.model.DemoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserOwnershipAndAccessControlTest {

    private val ownerUserId = "user_123_alex"
    private val strangerUserId = "user_456_sam"

    private val userItem = DemoItem(
        name = "HP Spectre Laptop",
        location = "Library Quiet Zone",
        date = "2026-11-22",
        description = "Silver 13-inch HP laptop with sticker",
        owner = "Alex",
        contact = "alex@campus.edu",
        isOwnedByCurrentUser = false,
        documentId = "doc_laptop_789",
        userId = ownerUserId,
        collectionName = "lost_items"
    )

    @Test
    fun testOwnerHasEditAndDeletePermission() {
        val currentLoggedInUser = ownerUserId

        val isOwner = currentLoggedInUser == userItem.userId
        val itemWithAccess = userItem.copy(isOwnedByCurrentUser = isOwner)

        assertTrue(isOwner)
        assertTrue(itemWithAccess.isOwnedByCurrentUser)
    }

    @Test
    fun testNonOwnerAccessIsDenied() {
        val currentLoggedInUser = strangerUserId

        val isOwner = currentLoggedInUser == userItem.userId
        val itemWithAccess = userItem.copy(isOwnedByCurrentUser = isOwner)

        assertFalse(isOwner)
        assertFalse(itemWithAccess.isOwnedByCurrentUser)

        val authorizationResult = verifyUpdateAuthorization(
            currentUserId = currentLoggedInUser,
            item = itemWithAccess
        )

        assertFalse(authorizationResult.isAuthorized)
        assertEquals("You are not authorized to edit this report.", authorizationResult.errorMessage)
    }

    @Test
    fun testUnauthenticatedUserAccessIsDenied() {
        val currentLoggedInUser: String? = null

        val authorizationResult = verifyUpdateAuthorization(
            currentUserId = currentLoggedInUser,
            item = userItem
        )

        assertFalse(authorizationResult.isAuthorized)
        assertEquals("You are not authorized to edit this report.", authorizationResult.errorMessage)
    }

    private fun verifyUpdateAuthorization(
        currentUserId: String?,
        item: DemoItem
    ): AuthorizationResult {
        return if (
            currentUserId == null ||
            item.userId != currentUserId ||
            item.documentId.isBlank() ||
            item.collectionName !in listOf("lost_items", "found_items")
        ) {
            AuthorizationResult(false, "You are not authorized to edit this report.")
        } else {
            AuthorizationResult(true, null)
        }
    }

    private data class AuthorizationResult(
        val isAuthorized: Boolean,
        val errorMessage: String?
    )
}
