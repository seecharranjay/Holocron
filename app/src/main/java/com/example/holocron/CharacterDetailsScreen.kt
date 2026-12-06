package com.example.holocron

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun CharacterDetailsScreen(
    navController: NavController,
    character: Character
) {

    val context = LocalContext.current

    var homeworld by remember(character.url) {
        mutableStateOf(context.getString(R.string.loading))
    }

    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    val characterId = character.url
        .trimEnd('/')
        .substringAfterLast('/')

    val favoriteRef = userId?.let {
        FirebaseDatabase.getInstance()
            .getReference("favorites")
            .child(it)
            .child(characterId)
    }

    LaunchedEffect(character.url) {

        try {
            homeworld = StarWarsAPI.getHomeworld(
                character.homeworld
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            homeworld = context.getString(R.string.unavailable)
        }
    }

    LaunchedEffect(userId, characterId) {

        favoriteRef?.get()
            ?.addOnSuccessListener { snapshot ->
                isFavorite = snapshot.exists()
            }
            ?.addOnFailureListener {
                message = context.getString(
                    R.string.check_favorites_failed
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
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

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    Color(0xFF1D2028),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = character.name
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.take(1) },
                color = Color(0xFFFFD700),
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = character.name,
            color = Color(0xFFFFD700),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        DetailRow(
            stringResource(R.string.birth_year),
            character.birthYear
        )

        DetailRow(
            stringResource(R.string.gender),
            character.gender
        )

        DetailRow(
            stringResource(R.string.height),
            stringResource(
                R.string.height_value,
                character.height
            )
        )

        DetailRow(
            stringResource(R.string.mass),
            stringResource(
                R.string.mass_value,
                character.mass
            )
        )

        DetailRow(
            stringResource(R.string.hair_color),
            character.hairColor
        )

        DetailRow(
            stringResource(R.string.skin_color),
            character.skinColor
        )

        DetailRow(
            stringResource(R.string.eye_color),
            character.eyeColor
        )

        DetailRow(
            stringResource(R.string.home_planet),
            homeworld
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                if (favoriteRef == null) {

                    message = context.getString(
                        R.string.login_required
                    )

                } else {

                    saving = true

                    if (isFavorite) {

                        favoriteRef.removeValue()
                            .addOnSuccessListener {

                                isFavorite = false
                                saving = false

                                message = context.getString(
                                    R.string.removed_favorite
                                )

                            }
                            .addOnFailureListener {

                                saving = false

                                message = context.getString(
                                    R.string.remove_failed
                                )
                            }

                    } else {

                        favoriteRef.setValue(character)
                            .addOnSuccessListener {

                                isFavorite = true
                                saving = false

                                message = context.getString(
                                    R.string.added_favorite
                                )

                            }
                            .addOnFailureListener {

                                saving = false

                                message = context.getString(
                                    R.string.save_failed
                                )
                            }
                    }
                }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color.Black
            )
        ) {

            Text(
                if (saving) {
                    stringResource(R.string.please_wait)
                } else if (isFavorite) {
                    stringResource(R.string.remove_favorite)
                } else {
                    stringResource(R.string.add_favorite)
                }
            )
        }

        if (message.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                color = Color.LightGray,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }

    HorizontalDivider(
        color = Color(0xFF343843)
    )
}