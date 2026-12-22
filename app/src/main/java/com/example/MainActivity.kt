package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.auth.AuthScreen
import com.example.auth.AuthViewModel
import com.example.data.InstaRepository
import com.example.ui.chat.ChatDetailScreen
import com.example.ui.chat.ChatListScreen
import com.example.ui.create.CreateScreen
import com.example.ui.home.HomeScreen
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.reels.ReelsScreen
import com.example.ui.search.SearchScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.InstaProTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            val auth = Firebase.auth
            var currentUser by remember { mutableStateOf(auth.currentUser) }

            InstaProTheme(darkTheme = isDarkTheme) {
                val repository = remember { InstaRepository(this) }

                if (currentUser == null) {
                    AuthScreen(
                        onSignedIn = { currentUser = auth.currentUser }
                    )
                } else {
                    MainAppScaffold(
                        repository = repository,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = { isDarkTheme = it },
                        onSignedOut = { currentUser = null }
                    )
                }
            }
        }
    }
}

@Composable
fun MainAppScaffold(
    repository: InstaRepository,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onSignedOut: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavRoutes = listOf("home", "search", "create", "reels", "profile")
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "search",
                        onClick = {
                            navController.navigate("search") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (currentRoute == "search") Icons.Filled.Search else Icons.Outlined.Search, contentDescription = "Search") },
                        label = { Text("Search") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "create",
                        onClick = {
                            navController.navigate("create") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (currentRoute == "create") Icons.Filled.AddBox else Icons.Outlined.AddBox, contentDescription = "Create") },
                        label = { Text("Create") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "reels",
                        onClick = {
                            navController.navigate("reels") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (currentRoute == "reels") Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary, contentDescription = "Reels") },
                        label = { Text("Reels") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = {
                            navController.navigate("profile") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (currentRoute == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    repository = repository,
                    onOpenChat = { navController.navigate("chat_list") },
                    onOpenNotifications = { navController.navigate("notifications") }
                )
            }
            composable("search") {
                SearchScreen(repository = repository)
            }
            composable("create") {
                CreateScreen(
                    repository = repository,
                    onPostCreated = { navController.navigate("home") }
                )
            }
            composable("reels") {
                ReelsScreen(repository = repository)
            }
            composable("profile") {
                ProfileScreen(
                    repository = repository,
                    onOpenSettings = { navController.navigate("settings") }
                )
            }
            composable("chat_list") {
                ChatListScreen(
                    repository = repository,
                    onOpenChat = { chatId, name -> navController.navigate("chat_detail/$chatId/$name") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("chat_detail/{chatId}/{name}") { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: "chat"
                val name = backStackEntry.arguments?.getString("name") ?: "Chat"
                ChatDetailScreen(
                    chatId = chatId,
                    recipientName = name,
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("notifications") {
                NotificationsScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    onLogout = onSignedOut,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
