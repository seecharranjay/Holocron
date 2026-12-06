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
fun SignUpScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color(0xFFFFD700),
        unfocusedBorderColor = Color.Gray,
        focusedLabelColor = Color(0xFFFFD700),
        unfocusedLabelColor = Color.LightGray
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = stringResource(R.string.join_galaxy),
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.create_holocron_account),
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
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
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = {
                Text(stringResource(R.string.confirm_password))
            },
            singleLine = true,
            enabled = !loading,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                errorMessage = ""

                if (email.isBlank() || password.isBlank()
                    || confirmPassword.isBlank()
                ) {

                    errorMessage = context.getString(
                        R.string.fill_all_fields
                    )

                } else if (password != confirmPassword) {

                    errorMessage = context.getString(
                        R.string.password_mismatch
                    )

                } else if (password.length < 6) {

                    errorMessage = context.getString(
                        R.string.password_length
                    )

                } else {

                    loading = true

                    auth.createUserWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->

                        loading = false

                        if (task.isSuccessful) {

                            auth.signOut()
                            navController.popBackStack()

                        } else {

                            errorMessage = context.getString(
                                R.string.signup_failed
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

            Text(stringResource(R.string.create_account))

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
                navController.popBackStack()
            },
            enabled = !loading
        ) {

            Text(
                text = stringResource(R.string.have_account),
                color = Color(0xFFFFD700)
            )
        }
    }
}