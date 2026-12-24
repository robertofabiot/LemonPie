package com.example.lemonpieapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.ui.theme.SoftInk

/** En teléfonos bajos se achican los números antes de tener que deslizar. */
fun numberHeight(available: Dp): Dp = ((available - 400.dp) / 2.4f).coerceIn(68.dp, 120.dp)

/** Un número enorme con su unidad y los botones para cambiarlo debajo. */
@Composable
fun BigNumber(
    text: String,
    value: Double,
    unit: String,
    name: String,
    height: Dp,
    onStep: (Boolean) -> Unit,
    numberModifier: Modifier = Modifier
) {
    Column {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            RollingNumber(text, value, numberStyle(text, height, maxWidth), Modifier.offset(x = (-4).dp).then(numberModifier))
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(unit, Modifier.weight(1f), color = SoftInk, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal))
            Row(Modifier.offset(x = 9.dp), Arrangement.spacedBy(20.dp)) {
                StepAction(LemonIcons.Minus, "Menos $name", { onStep(false) })
                StepAction(LemonIcons.Plus, "Más $name", { onStep(true) })
            }
        }
    }
}
