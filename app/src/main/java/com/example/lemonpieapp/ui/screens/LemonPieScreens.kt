package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
    onRoutineSelected: (Int) -> Unit,
    viewModel: com.example.lemonpieapp.ui.viewmodels.HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val routines by viewModel.routines.collectAsState()

    // Estado para controlar si se muestra la ventana flotante de "Nueva Rutina"
    var showAddDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var newRoutineName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

    androidx.compose.material3.Scaffold(
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Add, 
                    contentDescription = "Agregar Rutina"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Text(
                text = "Tus Rutinas",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(routines) { routine ->
                    RoutineCard(
                        name = routine.name,
                        onClick = { onRoutineSelected(routine.id) },
                        onDelete = { viewModel.deleteRoutine(routine) }
                    )
                }
            }
        }
    }

    // Ventana emergente (Dialog) para escribir el nombre de la rutina
    if (showAddDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nueva Rutina") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = newRoutineName,
                    onValueChange = { newRoutineName = it },
                    label = { Text("Nombre (ej. Día de Brazo)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addRoutine(newRoutineName)
                        newRoutineName = ""
                        showAddDialog = false
                    }
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun RoutineCard(name: String, onClick: () -> Unit, onDelete: () -> Unit = {}) { 
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, 
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar rutina",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                Text(text = "▶", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
@Composable
fun WorkoutScreen(
    onNavigateHome: () -> Unit, // <-- Agregamos el parámetro de navegación
    viewModel: com.example.lemonpieapp.ui.viewmodels.WorkoutViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val currentExercise by viewModel.currentExercise.collectAsState()
    val currentSetNumber by viewModel.currentSetNumber.collectAsState()

    val defaultRestTimeSeconds = 90

    var currentWeight by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(60.0) }
    var currentReps by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(10) }
    var currentRir by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }

    var isResting by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var timeLeft by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }

    // Pantalla de Victoria
    if (currentExercise == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "You deserve a LemonPie! 🍋",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // <-- Nuevo botón para volver al inicio
            Button(
                onClick = onNavigateHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "VOLVER AL INICIO",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        return
    }

    // Lógica del Temporizador en segundo plano
    androidx.compose.runtime.LaunchedEffect(key1 = isResting, key2 = timeLeft) {
        if (isResting && timeLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            timeLeft -= 1
        } else if (isResting && timeLeft <= 0) {
            isResting = false
        }
    }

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
                text = "Siguiente: ${currentExercise?.exercise?.name} (Serie $currentSetNumber)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            val minutes = timeLeft / 60
            val seconds = timeLeft % 60
            Text(
                text = String.format("%02d:%02d", minutes, seconds),
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 32.dp, bottom = 48.dp)
            ) {
                OutlinedButton(
                    onClick = { timeLeft = kotlin.math.max(0, timeLeft - 30) },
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

            TextButton(onClick = { isResting = false }) {
                Text(
                    text = "SALTAR DESCANSO",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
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
            // 3. UI Dinámica: Muestra el ID del ejercicio y la serie actual
            Text(
                text = "${currentExercise?.exercise?.name}",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )

            Text(
                text = "Serie $currentSetNumber de ${currentExercise?.routineExercise?.targetSets} | Meta: ${currentExercise?.routineExercise?.targetReps} repes",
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

            NumberInput(
                label = "Repeticiones en Reserva (RIR)",
                value = currentRir.toString(),
                onDecrease = { if (currentRir > 0) currentRir -= 1 },
                onIncrease = { currentRir += 1 }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.saveSetRecord(
                        weight = currentWeight,
                        reps = currentReps,
                        rir = currentRir
                    )

                    timeLeft = defaultRestTimeSeconds
                    isResting = true
                },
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