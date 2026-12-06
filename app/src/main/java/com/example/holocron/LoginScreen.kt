package com.example.holocron

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun LoginScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    val context = LocalContext.current

    val credentialsManager = remember {
        CredentialsManager(context)
    }

    var email by remember {
        mutableStateOf(credentialsManager.getEmail())
    }

    var password by remember {
        mutableStateOf(credentialsManager.getPassword())
    }

    var rememberCredentials by remember {
        mutableStateOf(credentialsManager.isRemembered())
    }

    var errorMessage by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = stringResource(R.string.holocron),
            color = Color(0xFFFFD700),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.explore_galaxy),
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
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

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            enabled = !loading,
            visualTransformation = PasswordVisualTransformation(),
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

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(R.string.remember_credentials),
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Switch(
                checked = rememberCredentials,
                onCheckedChange = {
                    rememberCredentials = it

                    if (!it) {
                        credentialsManager.clearCredentials()
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = Color(0xFFFFD700)
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                errorMessage = ""

                if (email.isBlank() || password.isBlank()) {

                    errorMessage = context.getString(
                        R.string.fill_all_fields
                    )

                } else {

                    loading = true

                    auth.signInWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->

                        loading = false

                        if (task.isSuccessful) {

                            try {

                                if (rememberCredentials) {

                                    credentialsManager.saveCredentials(
                                        email.trim(),
                                        password
                                    )

                                } else {

                                    credentialsManager.clearCredentials()

                                }

                            } catch (e: Exception) {

                                credentialsManager.clearCredentials()

                                android.widget.Toast.makeText(
                                    context,
                                    context.getString(
                                        R.string.remember_failed
                                    ),
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }

                            navController.navigate("explore") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }

                        } else {

                            errorMessage = context.getString(
                                R.string.login_failed
                            )

                        }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color.Black
            )
        ) {

            Text(stringResource(R.string.login))

        }

        if (loading) {

            Spacer(modifier = Modifier.height(16.dp))

            CircularProgressIndicator(
                color = Color(0xFFFFD700)
            )
        }

        if (errorMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = Color(0xFFFF7777)
            )
        }

        TextButton(
            onClick = {
                navController.navigate("signup")
            },
            enabled = !loading
        ) {

            Text(
                text = stringResource(R.string.no_account),
                color = Color(0xFFFFD700)
            )
        }
    }
}