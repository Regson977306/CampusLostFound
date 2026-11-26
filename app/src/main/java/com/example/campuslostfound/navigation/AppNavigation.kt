
package com.example.campuslostfound.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campuslostfound.notification.NotificationHelper
import com.example.campuslostfound.screens.EditItemScreen
import com.example.campuslostfound.screens.HomeScreen
import com.example.campuslostfound.screens.ItemDetailsScreen
import com.example.campuslostfound.screens.ItemsScreen
import com.example.campuslostfound.screens.LoginScreen
import com.example.campuslostfound.screens.RegisterScreen
import com.example.campuslostfound.screens.ReportItemScreen
import com.example.campuslostfound.screens.SearchScreen
import com.example.campuslostfound.viewmodel.ItemViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val REPORT_LOST = "report_lost"
    const val REPORT_FOUND = "report_found"
    const val LOST_ITEMS = "lost_items"
    const val FOUND_ITEMS = "found_items"
    const val SEARCH = "search"
    const val DETAILS = "details"
    const val EDIT_ITEM = "edit_item"
}

@Composable
fun AppNavigation() {

    val context = LocalContext.current
    val navController = rememberNavController()
    val itemViewModel: ItemViewModel = viewModel()

    val lostItems by itemViewModel.lostItems.collectAsState()
    val foundItems by itemViewModel.foundItems.collectAsState()

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var authError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    fun goToHome() {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.LOGIN) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (auth.currentUser != null) Routes.HOME else Routes.LOGIN
    ) {

        // LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { email, password ->
                    authError = null
                    isLoading = true

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            isLoading = false

                            if (task.isSuccessful) {
                                goToHome()
                            } else {
                                authError = task.exception?.localizedMessage
                                    ?: "Login failed. Please check your details."
                            }
                        }
                },
                onRegister = {
                    authError = null
                    navController.navigate(Routes.REGISTER)
                },
                authError = authError,
                isLoading = isLoading
            )
        }

        // REGISTER
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegister = { name, email, password ->
                    authError = null
                    isLoading = true

                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                val user = auth.currentUser

                                if (user == null) {
                                    isLoading = false
                                    authError =
                                        "Account created, but user information could not be retrieved."
                                } else {

                                    val userProfile = hashMapOf(
                                        "uid" to user.uid,
                                        "fullName" to name,
                                        "email" to email,
                                        "createdAt" to FieldValue.serverTimestamp()
                                    )

                                    db.collection("users")
                                        .document(user.uid)
                                        .set(userProfile)
                                        .addOnSuccessListener {
                                            isLoading = false
                                            goToHome()
                                        }
                                        .addOnFailureListener { exception ->
                                            isLoading = false
                                            authError =
                                                "Your account was created, but your profile could not be saved. You can still log in. ${exception.localizedMessage}"
                                        }
                                }

                            } else {
                                isLoading = false
                                authError = task.exception?.localizedMessage
                                    ?: "Registration failed. Please try again."
                            }
                        }
                },
                onBack = {
                    authError = null
                    navController.popBackStack()
                },
                authError = authError,
                isLoading = isLoading
            )
        }

        // HOME
        composable(Routes.HOME) {
            HomeScreen(
                lostItems = lostItems,
                foundItems = foundItems,
                onReportLost = {
                    navController.navigate(Routes.REPORT_LOST)
                },
                onReportFound = {
                    navController.navigate(Routes.REPORT_FOUND)
                },
                onLostItems = {
                    navController.navigate(Routes.LOST_ITEMS)
                },
                onFoundItems = {
                    navController.navigate(Routes.FOUND_ITEMS)
                },
                onSearch = {
                    navController.navigate(Routes.SEARCH)
                },
                onItemClick = { item ->
                    itemViewModel.selectItem(item)
                    navController.navigate(Routes.DETAILS)
                },
                onLogout = {
                    auth.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // REPORT LOST ITEM
        composable(Routes.REPORT_LOST) {

            var reportIsLoading by remember { mutableStateOf(false) }
            var reportError by remember { mutableStateOf<String?>(null) }

            ReportItemScreen(
                title = "Report Lost Item",
                onBack = {
                    if (!reportIsLoading) {
                        navController.popBackStack()
                    }
                },
                isLoading = reportIsLoading,
                errorMessage = reportError,
                onSubmit = { name, desc, loc, date, contact ->

                    if (!reportIsLoading) {
                        reportIsLoading = true
                        reportError = null

                        itemViewModel.addLostItem(
                            name,
                            desc,
                            loc,
                            date,
                            contact
                        ) { success, error ->

                            reportIsLoading = false

                            if (success) {
                                NotificationHelper.sendReportConfirmationNotification(context, name, "Lost")
                                val match = foundItems.find {
                                    it.name.contains(name, ignoreCase = true) || name.contains(it.name, ignoreCase = true)
                                }
                                if (match != null) {
                                    NotificationHelper.sendMatchNotification(context, name, match.location)
                                }
                                navController.popBackStack()
                            } else {
                                reportError = error
                                    ?: "Could not submit your lost item report."
                            }
                        }
                    }
                }
            )
        }

        // REPORT FOUND ITEM
        composable(Routes.REPORT_FOUND) {

            var reportIsLoading by remember { mutableStateOf(false) }
            var reportError by remember { mutableStateOf<String?>(null) }

            ReportItemScreen(
                title = "Report Found Item",
                onBack = {
                    if (!reportIsLoading) {
                        navController.popBackStack()
                    }
                },
                isLoading = reportIsLoading,
                errorMessage = reportError,
                onSubmit = { name, desc, loc, date, contact ->

                    if (!reportIsLoading) {
                        reportIsLoading = true
                        reportError = null

                        itemViewModel.addFoundItem(
                            name,
                            desc,
                            loc,
                            date,
                            contact
                        ) { success, error ->

                            reportIsLoading = false

                            if (success) {
                                NotificationHelper.sendReportConfirmationNotification(context, name, "Found")
                                val match = lostItems.find {
                                    it.name.contains(name, ignoreCase = true) || name.contains(it.name, ignoreCase = true)
                                }
                                if (match != null) {
                                    NotificationHelper.sendMatchNotification(context, match.name, loc)
                                }
                                navController.popBackStack()
                            } else {
                                reportError = error
                                    ?: "Could not submit your found item report."
                            }
                        }
                    }
                }
            )
        }

        // LOST ITEMS
        composable(Routes.LOST_ITEMS) {
            ItemsScreen(
                title = "Lost Items",
                items = lostItems,
                onBack = {
                    navController.popBackStack()
                },
                onItemClick = { item ->
                    itemViewModel.selectItem(item)
                    navController.navigate(Routes.DETAILS)
                }
            )
        }

        // FOUND ITEMS
        composable(Routes.FOUND_ITEMS) {
            ItemsScreen(
                title = "Found Items",
                items = foundItems,
                onBack = {
                    navController.popBackStack()
                },
                onItemClick = { item ->
                    itemViewModel.selectItem(item)
                    navController.navigate(Routes.DETAILS)
                }
            )
        }

        // SEARCH
        composable(Routes.SEARCH) {
            SearchScreen(
                lostItems = lostItems,
                foundItems = foundItems,
                onBack = {
                    navController.popBackStack()
                },
                onItemClick = { item ->
                    itemViewModel.selectItem(item)
                    navController.navigate(Routes.DETAILS)
                }
            )
        }

        // ITEM DETAILS
        composable(Routes.DETAILS) {
            ItemDetailsScreen(
                item = itemViewModel.selectedItem,
                onBack = {
                    navController.popBackStack()
                },
                onEdit = {
                    navController.navigate(Routes.EDIT_ITEM)
                },
                onDelete = { item, onResult ->
                    itemViewModel.deleteItem(item, onResult)
                }
            )
        }

        // EDIT ITEM
        composable(Routes.EDIT_ITEM) {

            val selectedItem = itemViewModel.selectedItem

            if (selectedItem == null) {

                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No item selected.")
                }

            } else {

                var editIsLoading by remember {
                    mutableStateOf(false)
                }

                var editError by remember {
                    mutableStateOf<String?>(null)
                }

                EditItemScreen(
                    item = selectedItem,
                    onBack = {
                        navController.popBackStack()
                    },
                    isLoading = editIsLoading,
                    errorMessage = editError,
                    onSave = { name, description, location, date, contact ->

                        editIsLoading = true
                        editError = null

                        itemViewModel.updateItem(
                            oldItem = selectedItem,
                            newName = name,
                            newDescription = description,
                            newLocation = location,
                            newDate = date,
                            newContact = contact
                        ) { success, error ->

                            editIsLoading = false

                            if (success) {
                                navController.popBackStack()
                            } else {
                                editError = error
                                    ?: "Could not update the report."
                            }
                        }
                    }
                )
            }
        }
    }
}
