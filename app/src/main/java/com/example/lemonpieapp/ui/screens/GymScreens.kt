package com.example.lemonpieapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.data.Backup
import com.example.lemonpieapp.data.entities.Inventory
import com.example.lemonpieapp.data.entities.LoadType
import com.example.lemonpieapp.data.entities.UnitSystem
import com.example.lemonpieapp.data.entities.WeightUnit
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.ui.backupName
import com.example.lemonpieapp.ui.components.Choice
import com.example.lemonpieapp.ui.components.Confirm
import com.example.lemonpieapp.ui.components.IconAction
import com.example.lemonpieapp.ui.components.LemonButton
import com.example.lemonpieapp.ui.components.LemonIcons
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.PromptPage
import com.example.lemonpieapp.ui.components.SmallStepper
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.components.TextAction
import com.example.lemonpieapp.ui.components.TitleField
import com.example.lemonpieapp.ui.components.UndoNotice
import com.example.lemonpieapp.ui.components.pressable
import com.example.lemonpieapp.ui.components.rememberLast
import com.example.lemonpieapp.ui.formatClock
import com.example.lemonpieapp.ui.formatDate
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.parseWeight
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.viewmodels.BackupViewModel
import com.example.lemonpieapp.ui.viewmodels.Equipment
import com.example.lemonpieapp.ui.viewmodels.EquipmentKind
import com.example.lemonpieapp.ui.viewmodels.GymState
import com.example.lemonpieapp.ui.viewmodels.GymViewModel
import com.example.lemonpieapp.ui.viewmodels.SettingsViewModel

private val UnitOptions = listOf(UnitSystem.KG to "kg", UnitSystem.LB to "lb", UnitSystem.HYBRID to "kg y lb")

private fun gymKey(id: Int) = "gimnasio-$id"
private fun equipmentKey(id: Int) = "equipo-$id"

@Composable
fun SettingsScreen(
    onOpenGym: (Int) -> Unit,
    onCreateGym: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    backup: BackupViewModel = hiltViewModel()
) {
    val gyms by viewModel.gyms.collectAsState()
    val rest by viewModel.restSeconds.collectAsState()
    val notice by backup.notice.collectAsState()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { file ->
        if (file != null) backup.export(file)
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { file -> if (file != null) backup.open(file) }
    DisposableEffect(backup) { onDispose(backup::clearNotice) }

    Page(hasTabs = true) {
        TabTitle("Ajustes")
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Descanso", style = MaterialTheme.typography.titleLarge)
            Box(Modifier.offset(x = 14.dp)) { SmallStepper(rest, "descanso", viewModel::changeRest, formatClock(rest.toLong())) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 28.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            SoftText("Gimnasios")
            IconAction(LemonIcons.Plus, "Agregar gimnasio", onCreateGym, Modifier.offset(x = 11.dp))
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = PageFade)) {
            items(gyms.orEmpty(), key = { it.id }) { gym ->
                ListRow(gym.name, Modifier.animateItem(), if (gym.isActive) "En uso" else "", gymKey(gym.id)) { onOpenGym(gym.id) }
            }
            item("exportar") { ListRow("Exportar datos", Modifier.animateItem().padding(top = 32.dp)) { export.launch(backupName()) } }
            // Se muestran todos los archivos, porque no todas las apps saben que un .json es un .json.
            item("importar") { ListRow("Importar datos", Modifier.animateItem()) { import.launch(arrayOf("*/*")) } }
            item("aviso") { BackupNotice(notice) }
        }
    }
    val found by backup.found.collectAsState()
    found?.let {
        Confirm(
            question = "¿Reemplazar tus datos?",
            detail = "${describe(it)} Lo que hay ahora en la app se borra.",
            onConfirm = { backup.restore(it) },
            onDismiss = backup::discard,
            action = "Importar"
        )
    }
}

/** De cuándo es un respaldo y cuánto trae: "El respaldo es del lunes 4 de enero y tiene 12 entrenamientos." */
private fun describe(backup: Backup): String {
    val date = formatDate(backup.createdAt).replaceFirstChar { it.lowercase() }
    val workouts = when (val count = backup.sets.distinctBy { it.sessionId }.size) {
        0 -> "no tiene entrenamientos"
        1 -> "tiene 1 entrenamiento"
        else -> "tiene $count entrenamientos"
    }
    return "El respaldo es del $date y $workouts."
}

/** Cómo salió la última copia. Un lector de pantalla lo lee al aparecer. */
@Composable
private fun BackupNotice(notice: String?) {
    AnimatedContent(
        notice,
        Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        transitionSpec = { fadeIn(Motion.page()) togetherWith fadeOut(Motion.quick()) },
        label = "aviso"
    ) { if (it != null) SoftText(it, Modifier.padding(top = 8.dp)) }
}

@Composable
fun NewGymScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    var name by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf(UnitSystem.KG) }
    PromptPage(
        value = name,
        onValueChange = { name = it },
        placeholder = "Nombre",
        confirm = "Crear gimnasio",
        isValid = name.isNotBlank(),
        onConfirm = { viewModel.create(name, units, onBack) },
        onBack = onBack
    ) { Choice(UnitOptions, units, { units = it }, Modifier.padding(top = 20.dp)) }
}

/** Un gimnasio. No hay botón de guardar: cada cambio se guarda al hacerlo. */
@Composable
fun GymScreen(
    onBack: () -> Unit,
    onOpenEquipment: (Int) -> Unit,
    onAddEquipment: () -> Unit,
    viewModel: GymViewModel = hiltViewModel()
) {
    val state = rememberLast(viewModel.state.collectAsState().value)
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        bottom = {
            AnimatedVisibility(
                state?.gym?.isActive == false,
                enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
                exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
            ) { LemonButton("Usar este gimnasio", viewModel::use, Modifier.padding(bottom = 12.dp)) }
            if (state != null) TextAction("Borrar gimnasio", { isDeleting = true }, color = SoftInk)
        }
    ) {
        if (state == null) return@Page
        val (gym, equipment) = state
        TitleField(gym.id, gym.name, viewModel::rename, "Nombre del gimnasio", gymKey(gym.id))
        Choice(UnitOptions, gym.unitSystem, viewModel::setUnits, Modifier.padding(top = 14.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 24.dp, bottom = PageFade)) {
            items(equipment, key = { it.type.id }) { item ->
                ListRow(item.type.name, Modifier.animateItem(), item.range(gym.unitSystem), equipmentKey(item.type.id)) {
                    onOpenEquipment(item.type.id)
                }
            }
            item { TextAction("Agregar equipo", onAddEquipment, Modifier.padding(top = 8.dp)) }
        }
    }
    if (isDeleting && state != null) {
        Confirm(
            question = "¿Borrar ${state.gym.name}?",
            detail = "También se borran los pesos que cargaste en él. Tus entrenamientos se conservan.",
            onConfirm = { viewModel.delete(onBack) },
            onDismiss = { isDeleting = false }
        )
    }
}

/** Del más liviano al más pesado: "2,5 a 30". Solo dice la unidad si no es la del gimnasio. Si se cuentan placas, cuántas son. */
private fun Equipment.range(units: UnitSystem): String {
    if (stack != null) return formatWeight(Weight(stack.toDouble(), WeightUnit.STACK))
    fun text(weight: Inventory) = formatWeight(weight.weightValue) + if (weight.unit.isObviousIn(units)) "" else " ${weight.unit.label}"
    return when (weights.size) {
        0 -> "Sin pesos"
        1 -> text(weights.single())
        else -> "${text(weights.first())} a ${text(weights.last())}"
    }
}

private fun WeightUnit.isObviousIn(units: UnitSystem) = name == units.name

private val KindOptions = listOf(
    EquipmentKind.FIXED to "Pesos fijos", EquipmentKind.WITH_PLATES to "Con discos", EquipmentKind.STACK to "Placas"
)

/** Qué números van en cada equipo, que es donde es fácil confundirse. */
private fun describe(kind: EquipmentKind, plates: String): String = when (kind) {
    EquipmentKind.FIXED -> "Cada peso ya viene armado, como en las mancuernas."
    EquipmentKind.WITH_PLATES -> "Aquí va lo que pesa sin discos. La app le suma los de $plates, iguales a cada lado."
    EquipmentKind.STACK -> "Para poleas y máquinas sin números: al entrenar anotas cuántas placas levantas."
}

private const val ABOUT_PLATES = "Van de a dos, uno a cada lado de la barra: con una de 20 y discos de 10, levantas 40."

/** Cómo se llama en la app la lista de discos. */
private fun GymState?.platesName() = this?.equipment?.find { it.type.loadType == LoadType.PLATES }?.type?.name ?: "Discos"

@Composable
fun NewEquipmentScreen(onBack: () -> Unit, viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(EquipmentKind.FIXED) }
    PromptPage(
        value = name,
        onValueChange = { name = it },
        placeholder = "Nombre",
        confirm = "Agregar equipo",
        isValid = name.isNotBlank(),
        onConfirm = { viewModel.addEquipment(name, kind, onBack) },
        onBack = onBack
    ) {
        Choice(KindOptions, kind, { kind = it }, Modifier.padding(top = 20.dp))
        SoftText(describe(kind, state.platesName()), Modifier.padding(top = 16.dp))
    }
}

/** Un equipo y los pesos que hay de él en el gimnasio. No hay botón de guardar: cada cambio se guarda al hacerlo. */
@Composable
fun EquipmentScreen(equipmentTypeId: Int, onBack: () -> Unit, onAdd: () -> Unit, viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    // Al borrarlo se sigue viendo mientras la pantalla se va.
    val item = rememberLast(state?.equipment?.find { it.type.id == equipmentTypeId })
    var removed by remember { mutableStateOf<Inventory?>(null) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    Page(
        navigation = LemonIcons.Back,
        onNavigation = onBack,
        action = { if (item?.stack == null) IconAction(LemonIcons.Plus, "Agregar peso", onAdd, Modifier.offset(x = 11.dp)) },
        bottom = {
            val last = rememberLast(removed)
            AnimatedVisibility(
                removed != null,
                enter = expandVertically(Motion.settle()) + fadeIn(Motion.page()),
                exit = shrinkVertically(Motion.settle()) + fadeOut(Motion.quick())
            ) {
                if (last != null) UndoNotice("Quitaste ${formatWeight(Weight(last.weightValue, last.unit))}.", {
                    removed?.let { viewModel.addWeight(it.equipmentTypeId, it.weightValue, it.unit) }
                    removed = null
                })
            }
            if (item != null && item.type.loadType != LoadType.PLATES) TextAction("Borrar equipo", { isDeleting = true }, color = SoftInk)
        }
    ) {
        val gym = state?.gym ?: return@Page
        val (type, weights) = item ?: return@Page
        TitleField(type.id, type.name, { viewModel.renameEquipment(type.id, it) }, "Nombre del equipo", equipmentKey(type.id))
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.weight(1f), contentPadding = PaddingValues(top = 14.dp, bottom = PageFade)) {
            item("carga", span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(bottom = 12.dp)) {
                    // Los discos no se cambian: son los que se suman a todo lo demás.
                    val arePlates = type.loadType == LoadType.PLATES
                    if (!arePlates) {
                        Choice(
                            KindOptions, item.kind,
                            {
                                removed = null
                                viewModel.setKind(item, it)
                            },
                            Modifier.padding(bottom = 12.dp)
                        )
                    }
                    val hint = when {
                        item.stack != null -> null
                        weights.isEmpty() -> "Toca + para agregar los que hay."
                        else -> "Toca un peso para quitarlo."
                    }
                    SoftText(listOfNotNull(if (arePlates) ABOUT_PLATES else describe(item.kind, state.platesName()), hint).joinToString(" "))
                }
            }
            if (item.stack != null) {
                item("placas", span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Cuántas tiene", style = MaterialTheme.typography.titleLarge)
                        Box(Modifier.offset(x = 14.dp)) { SmallStepper(item.stack, "placas", { viewModel.changeStack(type.id, it) }) }
                    }
                }
                return@LazyVerticalGrid
            }
            // La clave es el peso, y no su id, para que al deshacer vuelva a su lugar.
            items(weights, key = { "${it.weightValue}${it.unit}" }) { weight ->
                WeightCell(weight, showUnit = !weight.unit.isObviousIn(gym.unitSystem), Modifier.animateItem()) {
                    viewModel.removeWeight(weight)
                    removed = weight
                }
            }
        }
    }
    if (isDeleting && item != null) {
        val canDelete = item.usedBy.isEmpty()
        Confirm(
            question = if (canDelete) "¿Borrar ${item.type.name}?" else "${item.type.name} está en uso",
            detail = if (canDelete) "También se borran sus pesos en todos tus gimnasios. Tus entrenamientos se conservan." else inUse(item.usedBy),
            onConfirm = if (canDelete) ({ viewModel.deleteEquipment(equipmentTypeId, onBack) }) else null,
            onDismiss = { isDeleting = false }
        )
    }
}

/** "Press de banca y Press militar se hacen con este equipo. Cámbialo ahí antes de borrarlo." */
private fun inUse(exercises: List<String>): String {
    val names = when (exercises.size) {
        1 -> "${exercises.single()} se hace"
        2 -> "${exercises[0]} y ${exercises[1]} se hacen"
        else -> "${exercises[0]}, ${exercises[1]} y ${exercises.size - 2} más se hacen"
    }
    return "$names con este equipo. Cámbialo ahí antes de borrarlo."
}

@Composable
private fun WeightCell(weight: Inventory, showUnit: Boolean, modifier: Modifier, onRemove: () -> Unit) {
    val number = formatWeight(weight.weightValue)
    Box(
        modifier
            .pressable(pressedScale = 0.85f, onClick = onRemove)
            .clearAndSetSemantics {
                contentDescription = "Quitar $number ${weight.unit.label}"
                onClick { onRemove(); true }
            }
            .heightIn(min = 72.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                number, Modifier.alignByBaseline(), maxLines = 1,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Normal)
            )
            if (showUnit) SoftText(weight.unit.label, Modifier.alignByBaseline())
        }
    }
}

@Composable
fun NewWeightScreen(equipmentTypeId: Int, onBack: () -> Unit, viewModel: GymViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val units = state?.gym?.unitSystem
    var text by rememberSaveable { mutableStateOf("") }
    var chosenUnit by rememberSaveable { mutableStateOf(WeightUnit.KG) }
    val unit = when (units) {
        UnitSystem.KG -> WeightUnit.KG
        UnitSystem.LB -> WeightUnit.LB
        UnitSystem.HYBRID, null -> chosenUnit
    }
    val weight = parseWeight(text)
    PromptPage(
        value = text,
        onValueChange = { text = it },
        placeholder = "0",
        confirm = "Agregar peso",
        isValid = weight != null && units != null,
        onConfirm = { if (weight != null) viewModel.addWeight(equipmentTypeId, weight, unit, onBack) },
        onBack = onBack,
        style = MaterialTheme.typography.displayLarge.copy(fontSize = 96.sp),
        keyboardType = KeyboardType.Decimal
    ) {
        if (units == UnitSystem.HYBRID) {
            Choice(listOf(WeightUnit.KG to "kg", WeightUnit.LB to "lb"), chosenUnit, { chosenUnit = it }, Modifier.padding(top = 12.dp))
        } else {
            Text(unit.label, Modifier.padding(top = 8.dp), color = SoftInk, style = MaterialTheme.typography.titleLarge)
        }
    }
}
