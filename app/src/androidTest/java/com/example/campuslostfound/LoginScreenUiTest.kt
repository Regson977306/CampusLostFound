package com.example.campuslostfound

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campuslostfound.screens.LoginScreen
import com.example.campuslostfound.ui.theme.CampusLostFoundTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testLoginScreenDisplaysAndValidates() {
        composeTestRule.setContent {
            CampusLostFoundTheme {
                LoginScreen(onLogin = {}, onRegister = {})
            }
        }

        // Verify title is displayed
        composeTestRule.onNodeWithText("Campus Lost & Found").assertExists()

        // Click login with empty fields -> should show error
        composeTestRule.onNodeWithText("LOGIN").performClick()
        composeTestRule.onNodeWithText("Please enter your email and password.").assertExists()

        // Type email and password
        composeTestRule.onNodeWithText("Email").performTextInput("student@campus.edu")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")

        // Click login
        composeTestRule.onNodeWithText("LOGIN").performClick()
    }
}
