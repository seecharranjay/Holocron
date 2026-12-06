package com.example.holocron

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.CancellationException
import kotlin.math.sqrt
import android.util.Log
import androidx.compose.ui.res.stringResource

@Composable
fun RandomCharacterScreen(
    navController: NavController,
    onCharacterClick: (Character) -> Unit
) {

    val context = LocalContext.current

    val sensorManager = remember {
        context.getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager
    }

    val accelerometer = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )
    }

    var character by remember {
        mutableStateOf<Character?>(null)
    }

    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var randomRequest by remember { mutableStateOf(0) }

    LaunchedEffect(randomRequest) {

        if (randomRequest > 0) {

            loading = true
            errorMessage = ""

            try {

                character = StarWarsAPI.getRandomCharacter()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                errorMessage = context.getString(
                    R.string.random_error
                )

            } finally {

                loading = false

            }
        }
    }

    DisposableEffect(accelerometer) {

        var lastShakeTime = 0L

        val sensorListener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {

                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val acceleration = sqrt(
                    x * x + y * y + z * z
                )

                Log.d("ShakeSensor", "Acceleration: $acceleration")

                val currentTime = System.currentTimeMillis()

                if (
                    acceleration > 11 &&
                    currentTime - lastShakeTime > 1500 &&
                    !loading
                ) {
                    Log.d("ShakeSensor", "Acceleration: $acceleration")

                    lastShakeTime = currentTime
                    randomRequest++
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
            }
        }

        if (accelerometer != null) {

            sensorManager.registerListener(
                sensorListener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {

            sensorManager.unregisterListener(sensorListener)

        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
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

        Text(
            text = stringResource(R.string.random_character),
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.force_decide),
            color = Color.LightGray,
            fontSize = 16.sp
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            if (loading) {

                CircularProgressIndicator(
                    color = Color(0xFFFFD700)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.searching_galaxy),
                    color = Color.LightGray
                )

            } else if (character != null) {

                Text(
                    text = stringResource(R.string.force_chosen),
                    color = Color.LightGray,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                CharacterCard(
                    character = character!!,
                    onClick = {
                        character?.let {
                            onCharacterClick(it)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.tap_character),
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

            } else {

                Text(
                    text = "?",
                    color = Color(0xFFFFD700),
                    fontSize = 100.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.shake_device),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        R.string.discover_description
                    ),
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )
            }

            if (errorMessage.isNotEmpty()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = errorMessage,
                    color = Color.Red
                )
            }
        }

        if (accelerometer == null) {

            Text(
                text = stringResource(
                    R.string.sensor_unavailable
                ),
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                randomRequest++
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color.Black
            )
        ) {

            Text(stringResource(R.string.discover_random))

        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.shake_again),
            color = Color.LightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}