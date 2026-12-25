package com.example.lemonpieapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.lemonpieapp.ui.theme.Ink
import com.example.lemonpieapp.ui.theme.Paper
import com.example.lemonpieapp.ui.theme.SoftInk

val PageMargin = 28.dp

/** Alto de la barra de secciones, sin contar la del sistema. */
val TabBarHeight = 72.dp

/** Espacio al final de una lista, donde el contenido se desvanece. */
val PageFade = 24.dp

/**
 * Base de todas las pantallas: fondo, márgenes y barras del sistema.
 *
 * @param bottom lo que queda fijo abajo. El contenido se desvanece al llegar ahí.
 * @param hasTabs deja lugar para la barra de secciones.
 */
@Composable
fun Page(
    modifier: Modifier = Modifier,
    navigation: ImageVector? = null,
    navigationLabel: String = "Volver",
    onNavigation: () -> Unit = {},
    action: @Composable () -> Unit = {},
    hasTabs: Boolean = false,
    bottom: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val bottomInsets = if (hasTabs) WindowInsets.navigationBars else WindowInsets.navigationBars.union(WindowInsets.ime)
    val paper = Paper
    Box(modifier.fillMaxSize().background(paper), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(bottomInsets)
                .padding(start = PageMargin, end = PageMargin, top = 16.dp)
        ) {
            if (navigation != null) {
                Row(Modifier.fillMaxWidth().height(48.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    IconAction(navigation, navigationLabel, onNavigation, Modifier.offset(x = (-12).dp))
                    action()
                }
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().drawWithContent {
                    drawContent()
                    drawRect(
                        Brush.verticalGradient(
                            listOf(paper.copy(alpha = 0f), paper), startY = size.height - PageFade.toPx(), endY = size.height
                        ),
                        topLeft = Offset(-PageMargin.toPx(), size.height - PageFade.toPx()),
                        size = Size(size.width + 2 * PageMargin.toPx(), PageFade.toPx())
                    )
                },
                content = content
            )
            bottom()
            Spacer(Modifier.height(if (hasTabs) TabBarHeight else 24.dp))
        }
    }
}

/**
 * Deja que el contenido se salga [side] de cada margen. Sirve para que un texto con fondo o con
 * área táctil propia quede alineado con el resto de la pantalla.
 */
fun Modifier.bleed(side: Dp): Modifier = layout { measurable, constraints ->
    val extra = side.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth + 2 * extra))
    layout((placeable.width - 2 * extra).coerceIn(constraints.minWidth, constraints.maxWidth), placeable.height) {
        placeable.place(-extra, 0)
    }
}

/** Título de una sección principal, con una acción opcional a la derecha. */
@Composable
fun TabTitle(text: String, action: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp).heightIn(min = 48.dp),
        Arrangement.SpaceBetween,
        Alignment.CenterVertically
    ) {
        Title(text, Modifier.weight(1f))
        action()
    }
}

@Composable
fun Title(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, color = Ink, style = MaterialTheme.typography.headlineLarge)

@Composable
fun SoftText(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, color = SoftInk, style = MaterialTheme.typography.bodyLarge)

/** El nombre de lo que muestra la pantalla. Se edita tocándolo y se guarda al escribir. */
@Composable
fun TitleField(id: Int, name: String, onRename: (String) -> Unit, label: String, sharedKey: String) {
    var text by rememberSaveable(id) { mutableStateOf(name) }
    PlainField(
        text, { text = it; onRename(it) }, label,
        Modifier.padding(top = 12.dp).width(IntrinsicSize.Max).sharedName(sharedKey),
        placeholder = "Nombre"
    )
}

/** Lo que se acaba de quitar, con la opción de devolverlo. */
@Composable
fun UndoNotice(text: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        SoftText(text, Modifier.weight(1f, fill = false))
        TextAction("Deshacer", onUndo)
    }
}

/** Un texto que se edita donde está, sin caja alrededor. Si es largo, sigue en otra línea. */
@Composable
fun PlainField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    onDone: (() -> Unit)? = null
) {
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.replace("\n", "")) },
        modifier = modifier.semantics { contentDescription = label },
        textStyle = style.copy(color = Ink),
        singleLine = keyboardType == KeyboardType.Decimal,
        cursorBrush = SolidColor(Ink),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences, keyboardType = keyboardType, imeAction = ImeAction.Done
        ),
        keyboardActions = if (onDone == null) KeyboardActions.Default else KeyboardActions { onDone() },
        decorationBox = { field ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, color = SoftInk, style = style, maxLines = 1)
                field()
            }
        }
    )
}

/** Pide un solo dato: se abre con el teclado listo y se confirma con el botón o con el teclado. */
@Composable
fun PromptPage(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    confirm: String,
    isValid: Boolean,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    keyboardType: KeyboardType = KeyboardType.Text,
    options: @Composable ColumnScope.() -> Unit = {}
) {
    val focus = remember { FocusRequester() }
    // Un doble toque, o el botón y el teclado a la vez, no crean dos.
    var isConfirmed by remember { mutableStateOf(false) }
    val confirmOnce = {
        if (isValid && !isConfirmed) {
            isConfirmed = true
            onConfirm()
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Page(
        navigation = LemonIcons.Close,
        navigationLabel = "Cancelar",
        onNavigation = onBack,
        bottom = { LemonButton(confirm, confirmOnce, enabled = isValid) }
    ) {
        PlainField(
            value, onValueChange, placeholder,
            Modifier.fillMaxWidth().padding(top = 12.dp).focusRequester(focus),
            style, placeholder, keyboardType, confirmOnce
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = PageFade), content = options)
    }
}

/** Pregunta antes de perder algo que no se puede recuperar. Con [onConfirm] en null solo avisa que no se puede. */
@Composable
fun Confirm(question: String, detail: String, onConfirm: (() -> Unit)?, onDismiss: () -> Unit, action: String = "Borrar") {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(horizontal = PageMargin),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(question) },
        text = { Text(detail) },
        confirmButton = {
            TextAction(if (onConfirm == null) "Entendido" else action, { onDismiss(); onConfirm?.invoke() }, Modifier.padding(horizontal = 12.dp))
        },
        dismissButton = {
            if (onConfirm != null) TextAction("Cancelar", onDismiss, Modifier.padding(horizontal = 12.dp), color = SoftInk)
        }
    )
}
