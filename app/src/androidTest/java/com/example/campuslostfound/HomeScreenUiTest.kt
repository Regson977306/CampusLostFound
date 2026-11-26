package com.example.campuslostfound

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campuslostfound.model.DemoItem
import com.example.campuslostfound.screens.HomeScreen
import com.example.campuslostfound.ui.theme.CampusLostFoundTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testLostItems = listOf(
        DemoItem(
            name = "Lost Student ID",
            location = "Library",
            date = "2026-11-22",
            description = "Blue lanyard with student ID card",
            owner = "John",
            contact = "john@campus.edu",
            documentId = "101"
        )
    )

    private val testFoundItems = listOf(
        DemoItem(
            name = "Found Silver Watch",
            location = "Cafeteria",
            date = "2026-11-22",
            description = "Casio silver metallic watch",
            owner = "Staff",
            contact = "staff@campus.edu",
            documentId = "102"
        )
    )

    @Test
    fun testHomeScreenRendersDashboardAndItems() {
        composeTestRule.setContent {
            CampusLostFoundTheme {
                HomeScreen(
                    lostItems = testLostItems,
                    foundItems = testFoundItems,
                    onReportLost = {},
                    onReportFound = {},
                    onLostItems = {},
                    onFoundItems = {},
                    onSearch = {},
                    onItemClick = {},
                    onLogout = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Campus Lost & Found").assertIsDisplayed()
        composeTestRule.onNodeWithText("Community Recovery Hub").assertIsDisplayed()
        composeTestRule.onNodeWithText("Lost Student ID").assertIsDisplayed()
        composeTestRule.onNodeWithText("Found Silver Watch").assertIsDisplayed()

        composeTestRule.onNodeWithText("Lost").performClick()
        composeTestRule.onNodeWithText("Lost Student ID").assertIsDisplayed()

        composeTestRule.onNodeWithText("Search lost & found items instantly...")
            .performTextInput("Watch")
        composeTestRule.onNodeWithText("Found Silver Watch").assertIsDisplayed()
    }
}
