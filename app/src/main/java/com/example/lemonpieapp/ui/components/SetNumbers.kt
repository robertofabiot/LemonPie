package com.example.lemonpieapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.domain.Weight
import com.example.lemonpieapp.ui.formatWeight
import com.example.lemonpieapp.ui.theme.SoftInk
import com.example.lemonpieapp.ui.unitLabel

/** En teléfonos bajos se achican los números antes de tener que deslizar. */
fun numberHeight(available: Dp): Dp = ((available - 400.dp) / 2.4f).coerceIn(68.dp, 120.dp)

/**
 * El peso y las repeticiones de una serie, para cambiarlos ahí mismo.
 *
 * @param weight null si el ejercicio se hace sin peso.
 * @param note una línea bajo el título. Usa el espacio que ya hay, para no empujar lo demás.
 * @param reserve lo que queda abajo de todo, al alcance del pulgar.
 */
@Composable
fun SetNumbers(
    weight: Weight?,
    reps: Int,
    isUnilateral: Boolean,
    onWeight: (Boolean) -> Unit,
    onReps: (Boolean) -> Unit,
    weightModifier: Modifier = Modifier,
    repsModifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    note: @Composable () -> Unit = {},
    reserve: @Composable () -> Unit
) {
    BoxWithConstraints {
        val numberHeight = numberHeight(maxHeight)
        Column(
            Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                title()
                Box(Modifier.heightIn(min = numberHeight * 0.3f)) { note() }
                if (weight != null) {
                    BigNumber(formatWeight(weight.value), weight.load, weight.unitLabel, "peso", numberHeight, onWeight, weightModifier)
                    Spacer(Modifier.heightIn(min = numberHeight * 0.18f))
                }
                val unit = if (isUnilateral) "repeticiones por lado" else "repeticiones"
                BigNumber("$reps", reps.toDouble(), unit, "repeticiones", numberHeight, onReps, repsModifier)
            }
            Box(Modifier.padding(top = 20.dp)) { reserve() }
        }
    }
}

/** Un número enorme con su unidad y los botones para cambiarlo debajo. */
@Composable
private fun BigNumber(
    text: String,
    value: Double,
    unit: String,
    name: String,
    height: Dp,
    onStep: (Boolean) -> Unit,
    numberModifier: Modifier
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
