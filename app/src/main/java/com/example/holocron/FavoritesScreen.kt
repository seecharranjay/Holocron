package com.example.holocron

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun FavoritesScreen(
    navController: NavController,
    onCharacterClick: (Character) -> Unit
) {

    val context = LocalContext.current

    var favorites by remember {
        mutableStateOf<List<Character>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    DisposableEffect(userId) {

        val favoriteRef = userId?.let {
            FirebaseDatabase.getInstance()
                .getReference("favorites")
                .child(it)
        }

        val listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val characterList = mutableListOf<Character>()

                for (child in snapshot.children) {

                    val character = child.getValue(
                        Character::class.java
                    )

                    if (character != null) {
                        characterList.add(character)
                    }
                }

                favorites = characterList
                loading = false
                errorMessage = ""
            }

            override fun onCancelled(error: DatabaseError) {

                errorMessage = context.getString(
                    R.string.load_favorites_failed
                )

                loading = false
            }
        }

        if (favoriteRef != null) {

            favoriteRef.addValueEventListener(listener)

        } else {

            errorMessage = context.getString(
                R.string.login_required
            )

            loading = false
        }

        onDispose {
            favoriteRef?.removeEventListener(listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .padding(16.dp)
    ) {

        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text(
                text = stringResource(R.string.back),
                color = Color(0xFFFFD700)
            )
        }

        Text(
            text = stringResource(R.string.my_favorites),
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.saved_characters),
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (loading) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFFFD700)
                )
            }

        } else if (errorMessage.isNotEmpty()) {

            Text(
                text = errorMessage,
                color = Color.Red
            )

        } else if (favorites.isEmpty()) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = stringResource(R.string.no_favorites),
                    color = Color.White,
                    fontSize = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        R.string.save_your_favorites
                    ),
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD700),
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        stringResource(R.string.explore_characters)
                    )
                }
            }

        } else {

            Text(
                text = stringResource(
                    R.string.saved_count,
                    favorites.size
                ),
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(favorites) { character ->

                    CharacterCard(
                        character = character,
                        onClick = {
                            onCharacterClick(character)
                        }
                    )
                }
            }
        }
    }
}