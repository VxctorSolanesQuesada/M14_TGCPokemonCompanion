package com.M14.tcg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.M14.tcg.ui.screens.*
import com.M14.tcg.ui.theme.PokemonTCGTheme

enum class AppScreen { LOGIN, HOME, COLLECTION, PROFILE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PokemonTCGTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }
                var userId by remember { mutableStateOf("") }

                when (currentScreen) {
                    AppScreen.LOGIN -> LoginScreen(
                        onLoginSuccess = { uid ->
                            userId = uid
                            currentScreen = AppScreen.HOME
                        }
                    )
                    AppScreen.HOME -> HomeScreen(
                        userId = userId,
                        onNavigateToCollection = { currentScreen = AppScreen.COLLECTION },
                        onNavigateToProfile = { currentScreen = AppScreen.PROFILE }
                    )
                    AppScreen.COLLECTION -> CollectionScreen(
                        userId = userId,
                        onNavigateBack = { currentScreen = AppScreen.HOME }
                    )
                    AppScreen.PROFILE -> ProfileScreen(
                        userId = userId,
                        onNavigateBack = { currentScreen = AppScreen.HOME },
                        onLogout = {
                            userId = ""
                            currentScreen = AppScreen.LOGIN
                        }
                    )
                }
            }
        }
    }
}