package com.example.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.holocron.ui.theme.HolocronTheme
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HolocronTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    HolocronApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun HolocronApp(modifier: Modifier = Modifier) {

    val navController = rememberNavController()

    var selectedCharacter by remember {
        mutableStateOf<Character?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("signup") {
            SignUpScreen(navController)
        }

        composable("explore") {
            ExploreScreen(
                navController = navController,
                onCharacterClick = { character ->
                    selectedCharacter = character
                    navController.navigate("details")
                }
            )
        }

        composable("details") {
            selectedCharacter?.let { character ->
                CharacterDetailsScreen(
                    navController = navController,
                    character = character
                )
            }
        }

        composable("favorites") {

            FavoritesScreen(
                navController = navController,
                onCharacterClick = { character ->

                    selectedCharacter = character
                    navController.navigate("details")

                }
            )
        }

        composable("random") {

            RandomCharacterScreen(
                navController = navController,
                onCharacterClick = { character ->

                    selectedCharacter = character
                    navController.navigate("details")

                }
            )
        }
    }
}