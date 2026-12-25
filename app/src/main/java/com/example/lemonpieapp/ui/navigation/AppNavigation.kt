package com.example.lemonpieapp.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lemonpieapp.ui.components.LocalPageScope
import com.example.lemonpieapp.ui.components.LocalSharedScope
import com.example.lemonpieapp.ui.components.PageMargin
import com.example.lemonpieapp.ui.components.TabBarHeight
import com.example.lemonpieapp.ui.components.pressable
import com.example.lemonpieapp.ui.screens.AddExerciseScreen
import com.example.lemonpieapp.ui.screens.EquipmentScreen
import com.example.lemonpieapp.ui.screens.ExerciseScreen
import com.example.lemonpieapp.ui.screens.ExercisesScreen
import com.example.lemonpieapp.ui.screens.GymScreen
import com.example.lemonpieapp.ui.screens.HistoryScreen
import com.example.lemonpieapp.ui.screens.HomeScreen
import com.example.lemonpieapp.ui.screens.NewEquipmentScreen
import com.example.lemonpieapp.ui.screens.NewExerciseScreen
import com.example.lemonpieapp.ui.screens.NewGymScreen
import com.example.lemonpieapp.ui.screens.NewRoutineScreen
import com.example.lemonpieapp.ui.screens.NewWeightScreen
import com.example.lemonpieapp.ui.screens.PastWorkoutScreen
import com.example.lemonpieapp.ui.screens.RoutineScreen
import com.example.lemonpieapp.ui.screens.RoutinesScreen
import com.example.lemonpieapp.ui.screens.SetScreen
import com.example.lemonpieapp.ui.screens.SettingsScreen
import com.example.lemonpieapp.ui.screens.WorkoutScreen
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk

private enum class Tab(val route: String, val label: String) {
    HOME("home", "Hoy"),
    ROUTINES("routines", "Rutinas"),
    HISTORY("history", "Historial"),
    SETTINGS("settings", "Ajustes")
}

private const val WORKOUT = "workout/{routineId}"
private const val ROUTINE = "routine/{routineId}"

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavigation() {
    val controller = rememberNavController()
    val current by controller.currentBackStackEntryAsState()
    val tab = Tab.entries.find { it.route == current?.destination?.route }

    SharedTransitionLayout(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalSharedScope provides this) {
            Box(Modifier.fillMaxSize()) {
                NavHost(
                    controller, startDestination = Tab.HOME.route, Modifier.fillMaxSize(),
                    enterTransition = { enter(forward = true) },
                    exitTransition = { exit(forward = true) },
                    popEnterTransition = { enter(forward = false) },
                    popExitTransition = { exit(forward = false) }
                ) { destinations(controller) }
                TabBar(tab, Modifier.align(Alignment.BottomCenter)) { controller.openTab(it) }
            }
        }
    }
}

private fun NavGraphBuilder.destinations(controller: NavHostController) {
    page(Tab.HOME.route) { entry ->
        HomeScreen(
            onStart = { entry.whenReady { controller.navigate("workout/$it") } },
            onOpenRoutine = { entry.whenReady { controller.navigate("routine/$it") } },
            onCreateRoutine = { entry.whenReady { controller.navigate("routines/new") } }
        )
    }
    page(WORKOUT, "routineId") { entry ->
        WorkoutScreen(onExit = { entry.whenReady { controller.popBackStack() } })
    }

    page(Tab.ROUTINES.route) { entry ->
        RoutinesScreen(
            onOpen = { entry.whenReady { controller.navigate("routine/$it") } },
            onCreate = { entry.whenReady { controller.navigate("routines/new") } },
            onOpenExercises = { entry.whenReady { controller.navigate("exercises") } }
        )
    }
    page("routines/new") { entry ->
        NewRoutineScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            // Una rutina nueva se abre enseguida, para cargarle los días y los ejercicios.
            onCreated = { id ->
                entry.whenReady { controller.navigate("routine/$id") { popUpTo("routines/new") { inclusive = true } } }
            }
        )
    }
    page(ROUTINE, "routineId") { entry ->
        RoutineScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onAddExercise = { entry.whenReady { controller.navigate("routine/${entry.id("routineId")}/exercises") } }
        )
    }
    page("$ROUTINE/exercises", "routineId") { entry ->
        AddExerciseScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onCreate = { entry.whenReady { controller.navigate("routine/${entry.id("routineId")}/exercises/new") } }
        )
    }
    page("$ROUTINE/exercises/new", "routineId") { entry ->
        NewExerciseScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            // Ya quedó en la rutina: vuelve directo a ella.
            onCreated = { entry.whenReady { controller.popBackStack(ROUTINE, inclusive = false) } }
        )
    }

    page("exercises") { entry ->
        ExercisesScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onOpen = { entry.whenReady { controller.navigate("exercise/$it") } },
            onCreate = { entry.whenReady { controller.navigate("exercises/new") } }
        )
    }
    page("exercises/new") { entry ->
        val goBack: () -> Unit = { entry.whenReady { controller.popBackStack() } }
        NewExerciseScreen(onBack = goBack, onCreated = goBack)
    }
    page("exercise/{exerciseId}", "exerciseId") { entry ->
        ExerciseScreen(onBack = { entry.whenReady { controller.popBackStack() } })
    }

    page(Tab.HISTORY.route) { entry ->
        HistoryScreen(onOpen = { entry.whenReady { controller.navigate("history/$it") } })
    }
    page("history/{sessionId}", "sessionId") { entry ->
        PastWorkoutScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onOpenSet = { entry.whenReady { controller.navigate("set/$it") } }
        )
    }
    page("set/{setId}", "setId") { entry ->
        SetScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onWorkoutDeleted = { entry.whenReady { controller.popBackStack(Tab.HISTORY.route, inclusive = false) } }
        )
    }

    page(Tab.SETTINGS.route) { entry ->
        SettingsScreen(
            onOpenGym = { entry.whenReady { controller.navigate("gym/$it") } },
            onCreateGym = { entry.whenReady { controller.navigate("gyms/new") } }
        )
    }
    page("gyms/new") { entry -> NewGymScreen(onBack = { entry.whenReady { controller.popBackStack() } }) }
    page("gym/{gymId}", "gymId") { entry ->
        val gymId = entry.id("gymId")
        GymScreen(
            onBack = { entry.whenReady { controller.popBackStack() } },
            onOpenEquipment = { entry.whenReady { controller.navigate("gym/$gymId/weights/$it") } },
            onAddEquipment = { entry.whenReady { controller.navigate("gym/$gymId/equipment/new") } }
        )
    }
    page("gym/{gymId}/equipment/new", "gymId") { entry ->
        NewEquipmentScreen(onBack = { entry.whenReady { controller.popBackStack() } })
    }
    page("gym/{gymId}/weights/{typeId}", "gymId", "typeId") { entry ->
        EquipmentScreen(
            entry.id("typeId"),
            onBack = { entry.whenReady { controller.popBackStack() } },
            onAdd = { entry.whenReady { controller.navigate("gym/${entry.id("gymId")}/weights/${entry.id("typeId")}/new") } }
        )
    }
    page("gym/{gymId}/weights/{typeId}/new", "gymId", "typeId") { entry ->
        NewWeightScreen(entry.id("typeId"), onBack = { entry.whenReady { controller.popBackStack() } })
    }
}

/** Una pantalla con ids en su ruta, disponible para las animaciones de nombre compartido. */
private fun NavGraphBuilder.page(route: String, vararg ids: String, content: @Composable (NavBackStackEntry) -> Unit) =
    composable(route, ids.map { navArgument(it) { type = NavType.IntType } }) { entry ->
        CompositionLocalProvider(LocalPageScope provides this) { content(entry) }
    }

private fun NavBackStackEntry.id(name: String): Int = checkNotNull(arguments).getInt(name)

/** Ignora los toques repetidos mientras la pantalla se está yendo: volver dos veces cerraría otra. */
private fun NavBackStackEntry.whenReady(action: () -> Unit) {
    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) action()
}

private fun NavHostController.openTab(tab: Tab) = navigate(tab.route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

// --- Cómo entra y sale cada pantalla ---

private typealias PageChange = AnimatedContentTransitionScope<NavBackStackEntry>

/** Hacia dónde queda la otra sección en la barra, o null si no es un cambio de sección. */
private fun PageChange.tabDirection(): Int? {
    val from = Tab.entries.find { it.route == initialState.destination.route } ?: return null
    val to = Tab.entries.find { it.route == targetState.destination.route } ?: return null
    return if (to > from) 1 else -1
}

private fun PageChange.enter(forward: Boolean): EnterTransition {
    val tabs = tabDirection()
    return when {
        tabs != null -> slideInHorizontally(Motion.page()) { tabs * it / 10 } + fadeIn(Motion.pageAfter(80))
        forward && targetState.destination.route == WORKOUT -> slideInVertically(Motion.page()) { it }
        !forward && initialState.destination.route == WORKOUT -> EnterTransition.None
        forward -> slideInHorizontally(Motion.page()) { it / 5 } + fadeIn(Motion.pageAfter(Motion.NAME_TRAVEL))
        else -> slideInHorizontally(Motion.page()) { -it / 10 } + fadeIn(Motion.pageAfter(80))
    }
}

private fun PageChange.exit(forward: Boolean): ExitTransition {
    val tabs = tabDirection()
    return when {
        tabs != null -> slideOutHorizontally(Motion.page()) { -tabs * it / 10 } + fadeOut(Motion.quick())
        // La pantalla de abajo espera quieta mientras el entrenamiento la cubre.
        forward && targetState.destination.route == WORKOUT -> ExitTransition.KeepUntilTransitionsFinished
        !forward && initialState.destination.route == WORKOUT -> slideOutVertically(Motion.page()) { it }
        forward -> slideOutHorizontally(Motion.page()) { -it / 10 } + fadeOut(Motion.quick())
        else -> slideOutHorizontally(Motion.page()) { it / 5 } + fadeOut(Motion.quick())
    }
}

@Composable
private fun TabBar(selected: Tab?, modifier: Modifier, onSelect: (Tab) -> Unit) {
    AnimatedVisibility(
        selected != null, modifier,
        enter = slideInVertically(Motion.page()) { it } + fadeIn(Motion.page()),
        exit = slideOutVertically(Motion.page()) { it } + fadeOut(Motion.quick())
    ) {
        BoxWithConstraints(Modifier.widthIn(max = 480.dp).navigationBarsPadding().padding(horizontal = PageMargin)) {
            val style = tabStyle(maxWidth)
            Row(Modifier.fillMaxWidth().height(TabBarHeight), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Tab.entries.forEach { tab -> TabItem(tab.label, tab == selected, style) { onSelect(tab) } }
            }
        }
    }
}

/** El tamaño con que todas las secciones entran en una línea, aunque la letra del sistema sea muy grande. */
@Composable
private fun tabStyle(width: Dp): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val base = MaterialTheme.typography.bodyLarge
    return remember(width, density) {
        with(density) {
            val words = Tab.entries.sumOf { measurer.measure(it.label, base.copy(fontWeight = FontWeight.SemiBold)).size.width }
            val gaps = 14.dp.toPx() * (Tab.entries.size - 1)
            base.copy(fontSize = base.fontSize * ((width.toPx() - gaps) / words).coerceAtMost(1f))
        }
    }
}

/** Dibuja las dos versiones, suave y marcada, para pasar de una a otra sin que se mueva el resto. */
@Composable
private fun TabItem(label: String, isSelected: Boolean, style: TextStyle, onClick: () -> Unit) {
    val strength by animateFloatAsState(if (isSelected) 1f else 0f, Motion.quick(), label = "sección")
    Box(
        Modifier.pressable(onClick = onClick).semantics { selected = isSelected }.height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, Modifier.graphicsLayer { alpha = 1f - strength }, color = SoftInk, style = style)
        Text(
            label, Modifier.graphicsLayer { alpha = strength }.clearAndSetSemantics {},
            color = Ink, style = style.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}
