package com.example.lemonpieapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lemonpieapp.domain.WeekDay
import com.example.lemonpieapp.ui.theme.Lemon
import com.example.lemonpieapp.ui.theme.LemonInk
import com.example.lemonpieapp.ui.theme.Motion
import com.example.lemonpieapp.ui.theme.SoftInk

/** Los siete días. Se pueden elegir varios. */
@Composable
fun WeekDayPicker(weekDays: Int, onToggle: (WeekDay) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.bleed(18.dp).fillMaxWidth()) {
        WeekDay.entries.forEach { day ->
            DayItem(day, day.isIn(weekDays), Modifier.weight(1f)) { onToggle(day) }
        }
    }
}

@Composable
private fun DayItem(day: WeekDay, isOn: Boolean, modifier: Modifier, onToggle: () -> Unit) {
    val size by animateFloatAsState(if (isOn) 1f else 0f, if (isOn) Motion.bounce() else Motion.quick(), label = "círculo")
    val ink by animateColorAsState(if (isOn) LemonInk else SoftInk, Motion.quick(), label = "letra")
    Box(
        modifier
            .height(48.dp)
            .pressable(pressedScale = 0.85f, onClick = onToggle)
            .clearAndSetSemantics {
                contentDescription = day.full
                selected = isOn
                onClick { onToggle(); true }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .widthIn(max = 46.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer { scaleX = size; scaleY = size }
                .background(Lemon, CircleShape)
        )
        Text(
            day.initial, color = ink,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal)
        )
    }
}
