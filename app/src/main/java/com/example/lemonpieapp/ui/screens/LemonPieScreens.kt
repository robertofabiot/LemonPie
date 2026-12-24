package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.ui.parseWeight

@Composable
fun HomeScreen(
    onRoutineSelected: (Int) -> Unit,
    onNavigateConfig: () -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tus Rutinas",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onNavigateConfig) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configuración",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (routines.isEmpty()) {
                Text(
                    text = "Aún no hay rutinas. Toca + para crear una.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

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
                onIncrease = { if (currentRir < 3) currentRir += 1 } // 3 significa 3 o más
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
fun ConfigScreen(
    viewModel: com.example.lemonpieapp.ui.viewmodels.ConfigViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val gymProfiles by viewModel.gymProfiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val inventoryList by viewModel.inventoryList.collectAsState()
    val equipmentTypes by viewModel.equipmentTypes.collectAsState()

    var showAddProfileDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var newProfileName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var newProfileUnitSystem by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(UnitSystem.HYBRID) }

    var showAddInventoryDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var weightValue by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    
    var showAddCategoryDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var newCategoryName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var newCategoryAcceptsPlates by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    
    // Si el perfil es LB o KG, forzamos la unidad. Si es HYBRID, por defecto a kg.
    val defaultUnit = if (activeProfile?.unitSystem == UnitSystem.LB) WeightUnit.LB else WeightUnit.KG
    var unit by androidx.compose.runtime.remember(activeProfile) { androidx.compose.runtime.mutableStateOf(defaultUnit) }
    
    // Los equipos sin peso no llevan inventario.
    val weightedTypes = equipmentTypes.filter { it.loadType != LoadType.BODYWEIGHT }
    var selectedEquipmentTypeId by androidx.compose.runtime.remember(equipmentTypes) {
        androidx.compose.runtime.mutableStateOf(weightedTypes.firstOrNull()?.id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Gestor de Perfiles",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Perfil Activo: ${activeProfile?.let { "${it.name} (${it.unitSystem})" } ?: "Ninguno"}")
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(modifier = Modifier.height(150.dp)) {
            items(gymProfiles) { profile ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${profile.name} [${profile.unitSystem}]")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!profile.isActive) {
                            Button(onClick = { viewModel.setActiveProfile(profile.id) }) {
                                Text("Activar")
                            }
                        }
                        IconButton(onClick = { viewModel.deleteGymProfile(profile) }) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar"
                            )
                        }
                    }
                }
            }
        }
        
        Button(onClick = { showAddProfileDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar Perfil de Gimnasio")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Inventario (${activeProfile?.name ?: "Ninguno"})",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            val groupedInventory = inventoryList.groupBy { it.equipmentTypeId }
            groupedInventory.forEach { (typeId, items) ->
                val typeName = equipmentTypes.find { it.id == typeId }?.name ?: "Categoría $typeId"
                item {
                    Text(
                        text = typeName,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(items) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${item.weightValue} ${item.unit.label}")
                        IconButton(onClick = { viewModel.deleteInventory(item) }) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
        
        
        if (activeProfile != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showAddInventoryDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("Agregar Peso")
                }
                androidx.compose.material3.OutlinedButton(onClick = { showAddCategoryDialog = true }, modifier = Modifier.weight(1f)) {
                    Text("Nueva Categoría")
                }
            }
        }
    }

    if (showAddProfileDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            title = { Text("Nuevo Perfil de Gimnasio") },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(
                        value = newProfileName,
                        onValueChange = { newProfileName = it },
                        label = { Text("Nombre (ej. Principal)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Sistema de Unidades:")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = newProfileUnitSystem == UnitSystem.HYBRID, onClick = { newProfileUnitSystem = UnitSystem.HYBRID })
                        Text("Híbrido")
                        Spacer(modifier = Modifier.width(8.dp))
                        RadioButton(selected = newProfileUnitSystem == UnitSystem.KG, onClick = { newProfileUnitSystem = UnitSystem.KG })
                        Text("KG")
                        Spacer(modifier = Modifier.width(8.dp))
                        RadioButton(selected = newProfileUnitSystem == UnitSystem.LB, onClick = { newProfileUnitSystem = UnitSystem.LB })
                        Text("LB")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newProfileName.isNotBlank(),
                    onClick = {
                        viewModel.addGymProfile(newProfileName, newProfileUnitSystem)
                        newProfileName = ""
                        newProfileUnitSystem = UnitSystem.HYBRID
                        showAddProfileDialog = false
                    }
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showAddInventoryDialog) {
        val parsedWeight = parseWeight(weightValue)
        val equipmentTypeId = selectedEquipmentTypeId
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddInventoryDialog = false },
            title = { Text("Agregar Equipo") },
            text = {
                Column {
                    // EquipementType Selection
                    Text("Categoría:")
                    // Para simplificar, usamos botones de radio si hay pocos tipos, o un Column de botones
                    LazyColumn(modifier = Modifier.heightIn(max = 100.dp)) {
                        items(weightedTypes) { type ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { selectedEquipmentTypeId = type.id }) {
                                RadioButton(selected = selectedEquipmentTypeId == type.id, onClick = { selectedEquipmentTypeId = type.id })
                                Text(type.name)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    androidx.compose.material3.OutlinedTextField(
                        value = weightValue,
                        onValueChange = { weightValue = it },
                        label = { Text("Peso (ej. 20,5)") },
                        isError = weightValue.isNotBlank() && parsedWeight == null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    if (activeProfile?.unitSystem == UnitSystem.HYBRID) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = unit == WeightUnit.KG, onClick = { unit = WeightUnit.KG })
                            Text("kg")
                            Spacer(modifier = Modifier.width(8.dp))
                            RadioButton(selected = unit == WeightUnit.LB, onClick = { unit = WeightUnit.LB })
                            Text("lb")
                        }
                    } else {
                        // Display the fixed unit for info
                        Text("Unidad: ${unit.label}", modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.secondary)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = parsedWeight != null && equipmentTypeId != null,
                    onClick = {
                        if (parsedWeight != null && equipmentTypeId != null) {
                            viewModel.addInventory(equipmentTypeId, parsedWeight, unit)
                            weightValue = ""
                            showAddInventoryDialog = false
                        }
                    }
                ) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { showAddInventoryDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showAddCategoryDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Nueva Categoría") },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text("Nombre (ej. Bandas Elásticas)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(
                            checked = newCategoryAcceptsPlates,
                            onCheckedChange = { newCategoryAcceptsPlates = it }
                        )
                        Text("¿Utiliza discos? (Permite calcular combinaciones)")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCategoryName.isNotBlank()) {
                        viewModel.addEquipmentType(newCategoryName, newCategoryAcceptsPlates)
                        newCategoryName = ""
                        newCategoryAcceptsPlates = false
                        showAddCategoryDialog = false
                    }
                }) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancelar") }
            }
        )
    }
}