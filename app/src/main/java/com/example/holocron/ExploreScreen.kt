package com.example.holocron

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun ExploreScreen(
    navController: NavController,
    onCharacterClick: (Character) -> Unit
) {

    val context = LocalContext.current

    var characters by remember {
        mutableStateOf<List<Character>>(emptyList())
    }

    var search by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(1) }
    var hasNextPage by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var retry by remember { mutableStateOf(0) }

    LaunchedEffect(searchQuery, page, retry) {

        loading = true
        errorMessage = ""

        try {

            val result = StarWarsAPI.getCharacters(
                searchQuery,
                page
            )

            characters = result.first
            hasNextPage = result.second

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            characters = emptyList()
            hasNextPage = false
            errorMessage = context.getString(
                R.string.load_error
            )

        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(R.string.holocron),
                color = Color(0xFFFFD700),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    FirebaseAuth.getInstance().signOut()

                    navController.navigate("login") {
                        popUpTo("explore") {
                            inclusive = true
                        }
                    }
                }
            ) {
                Text(
                    text = stringResource(R.string.log_out),
                    color = Color(0xFFFFD700)
                )
            }
        }

        Text(
            text = stringResource(R.string.explore_galaxy),
            color = Color.LightGray,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                onClick = {
                    navController.navigate("favorites")
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFFD700)
                )
            ) {
                Text(stringResource(R.string.my_favorites))
            }

            OutlinedButton(
                onClick = {
                    navController.navigate("random")
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFFFD700)
                )
            ) {
                Text(stringResource(R.string.random))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = {
                Text(stringResource(R.string.search_characters))
            },
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFFFD700),
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color(0xFFFFD700),
                unfocusedLabelColor = Color.LightGray
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                searchQuery = search.trim()
                page = 1
                retry++
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color.Black
            )
        ) {
            Text(stringResource(R.string.search))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (loading) {

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFFFD700)
                )
            }

        } else if (errorMessage.isNotEmpty()) {

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = errorMessage,
                    color = Color.Red
                )

                Button(onClick = { retry++ }) {
                    Text(stringResource(R.string.retry))
                }
            }

        } else if (characters.isEmpty()) {

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_characters),
                    color = Color.LightGray
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(characters) { character ->

                    CharacterCard(
                        character = character,
                        onClick = {
                            onCharacterClick(character)
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = { page-- },
                enabled = page > 1 && !loading
            ) {
                Text(
                    text = stringResource(R.string.previous),
                    color = Color.LightGray
                )
            }

            Text(
                text = stringResource(
                    R.string.page_number,
                    page
                ),
                color = Color.White
            )

            TextButton(
                onClick = { page++ },
                enabled = hasNextPage && !loading
            ) {
                Text(
                    text = stringResource(R.string.next),
                    color = Color.LightGray
                )
            }
        }
    }
}

@Composable
fun CharacterCard(
    character: Character,
    onClick: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1D2028)
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(
                        Color(0xFF343843),
                        RoundedCornerShape(8.dp)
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = character.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(
                        R.string.birth_year_value,
                        character.birthYear
                    ),
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Text(
                    text = stringResource(
                        R.string.gender_value,
                        character.gender
                    ),
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
            }
        }
    }
}