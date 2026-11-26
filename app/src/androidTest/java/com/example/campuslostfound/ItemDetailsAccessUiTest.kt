package com.example.campuslostfound

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campuslostfound.model.DemoItem
import com.example.campuslostfound.screens.ItemDetailsScreen
import com.example.campuslostfound.ui.theme.CampusLostFoundTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemDetailsAccessUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val ownedItem = DemoItem(
        name = "My Lost Wallet",
        location = "Student Union",
        date = "2026-11-22",
        description = "Brown leather wallet",
        owner = "Me",
        contact = "me@campus.edu",
        isOwnedByCurrentUser = true,
        documentId = "doc_101",
        userId = "user_me"
    )

    private val unownedItem = DemoItem(
        name = "Stranger's Found Keys",
        location = "Gym",
        date = "2026-11-22",
        description = "Car keys with red keychain",
        owner = "Other Student",
        contact = "other@campus.edu",
        isOwnedByCurrentUser = false,
        documentId = "doc_102",
        userId = "user_other"
    )

    @Test
    fun testOwnerSeesEditAndDeleteControls() {
        composeTestRule.setContent {
            CampusLostFoundTheme {
                ItemDetailsScreen(
                    item = ownedItem,
                    onBack = {},
                    onEdit = {},
                    onDelete = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("My Lost Wallet").assertIsDisplayed()
        composeTestRule.onNodeWithText("EDIT POST").assertIsDisplayed()
        composeTestRule.onNodeWithText("DELETE POST").assertIsDisplayed()
    }

    @Test
    fun testNonOwnerCannotSeeEditOrDeleteControls() {
        composeTestRule.setContent {
            CampusLostFoundTheme {
                ItemDetailsScreen(
                    item = unownedItem,
                    onBack = {},
                    onEdit = {},
                    onDelete = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Stranger's Found Keys").assertIsDisplayed()
        composeTestRule.onNodeWithText("EDIT POST").assertDoesNotExist()
        composeTestRule.onNodeWithText("DELETE POST").assertDoesNotExist()
    }
}
