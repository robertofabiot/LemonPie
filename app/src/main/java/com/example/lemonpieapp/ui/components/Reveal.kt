package com.example.lemonpieapp.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.hypot

/**
 * Destapa el contenido con un círculo que crece desde [from] hasta cubrir toda la pantalla.
 *
 * @param progress de 0 a 1. Se lee al dibujar, así que no recompone en cada cuadro.
 */
fun Modifier.circleReveal(from: Offset, progress: () -> Float): Modifier = drawWithContent {
    val fraction = progress()
    if (fraction >= 1f) {
        drawContent()
        return@drawWithContent
    }
    val center = if (from.isSpecified) from else Offset(size.width / 2, size.height)
    val farthest = hypot(maxOf(center.x, size.width - center.x), maxOf(center.y, size.height - center.y))
    val radius = lerp(if (from.isSpecified) 35.dp.toPx() else 0f, farthest, fraction)
    clipPath(Path().apply { addOval(Rect(center, radius)) }) { this@drawWithContent.drawContent() }
}
