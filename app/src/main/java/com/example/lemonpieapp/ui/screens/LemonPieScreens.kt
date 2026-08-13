package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.ui.viewmodels.WorkoutViewModel

@Composable
fun HomeScreen(
    onRoutineSelected: (Int) -> Unit, // Ahora enviamos el ID numérico de la rutina
    viewModel: com.example.lemonpieapp.ui.viewmodels.HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    // Observamos los datos en tiempo real desde el ViewModel
    val routines by viewModel.routines.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Tus Rutinas",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 40.dp, bottom = 32.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(routines) { routine ->
                RoutineCard(
                    name = routine.name,
                    // Al hacer clic, enviamos el ID real de la rutina hacia el sistema de navegación
                    onClick = { onRoutineSelected(routine.id) }
                )
            }
        }
    }
}

@Composable
fun RoutineCard(name: String, onClick: () -> Unit) { // <-- 3. Parámetro onClick
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // <-- 4. Hace que la tarjeta responda al toque
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = "▶", color = MaterialTheme.colorScheme.primary)
        }
    }
}
@Composable
fun WorkoutScreen(viewModel: WorkoutViewModel = hiltViewModel()) {
    // ... (deja todo tu código actual de estados y lógica del reloj igual)
    // 1. Centralización temporal de la configuración (luego vendrá de DataStore/Room)
    val defaultRestTimeSeconds = 90

    // Estados de la serie
    var currentWeight by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(60.0) }
    var currentReps by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(10) }
    var currentRir by remember { mutableStateOf(0) }

    // Estados del descanso
    var isResting by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var timeLeft by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }

    // 2. Lógica del Temporizador en segundo plano
    androidx.compose.runtime.LaunchedEffect(key1 = isResting, key2 = timeLeft) {
        if (isResting && timeLeft > 0) {
            kotlinx.coroutines.delay(1000L) // Espera 1 segundo
            timeLeft -= 1
        } else if (isResting && timeLeft <= 0) {
            isResting = false // El tiempo se acabó, volvemos a la pantalla de la serie
        }
    }

    // 3. Control de Vistas: Si está descansando muestra el reloj, si no, muestra los controles
    if (isResting) {
        // --- PANTALLA DE DESCANSO ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Siguiente: Press de Banca",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Formateador simple para mostrar el tiempo en "MM:SS"
            val minutes = timeLeft / 60
            val seconds = timeLeft % 60
            Text(
                text = String.format("%02d:%02d", minutes, seconds),
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Botones rápidos de ajuste
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 32.dp, bottom = 48.dp)
            ) {
                OutlinedButton(
                    onClick = { timeLeft = maxOf(0, timeLeft - 30) }, // Evita que baje de 0
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Text("-30s", fontSize = 18.sp)
                }
                OutlinedButton(
                    onClick = { timeLeft += 30 },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Text("+30s", fontSize = 18.sp)
                }
            }

            // Botón para saltar el descanso
            TextButton(
                onClick = { isResting = false }
            ) {
                Text(
                    text = "SALTAR DESCANSO",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error // Usamos el Brandy para el salto
                )
            }
        }
    } else {
        // --- PANTALLA DE ENTRENAMIENTO ACTIVO ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Press de Banca",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )

            Text(
                text = "Objetivo: 10 repes con 60 kg",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            NumberInput(
                label = "Peso utilizado (kg)",
                value = currentWeight.toString(),
                onDecrease = { if (currentWeight > 0) currentWeight -= 2.5 },
                onIncrease = { currentWeight += 2.5 }
            )

            Spacer(modifier = Modifier.height(24.dp))

            NumberInput(
                label = "Repeticiones logradas",
                value = currentReps.toString(),
                onDecrease = { if (currentReps > 0) currentReps -= 1 },
                onIncrease = { currentReps += 1 }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Nuevo control para el RIR
            NumberInput(
                label = "Repeticiones en Reserva (RIR)",
                value = currentRir.toString(),
                onDecrease = { if (currentRir > 0) currentRir -= 1 },
                onIncrease = { currentRir += 1 }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    // Llamamos al ViewModel para guardar la serie en Room
                    viewModel.saveSetRecord(
                        sessionId = 1,
                        routineExerciseId = 1,
                        setNumber = 1,
                        weight = currentWeight,
                        reps = currentReps,
                        rir = currentRir
                    )
                    // Iniciamos el descanso
                    timeLeft = defaultRestTimeSeconds
                    isResting = true
                },
                // ... (resto del código del botón),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "REGISTRAR SERIE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Componente reutilizable para los botones de + y -
@Composable
fun NumberInput(label: String, value: String, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            // Botón Menos (-)
            FilledIconButton(
                onClick = onDecrease,
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Text("-", fontSize = 40.sp, color = MaterialTheme.colorScheme.onSurface)
            }

            // Valor central
            Text(
                text = value,
                fontSize = 56.sp, // Tamaño grande pero no exagerado
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(120.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            // Botón Más (+)
            FilledIconButton(
                onClick = onIncrease,
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Text("+", fontSize = 40.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun ConfigScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Configuración e Inventario")
    }
}