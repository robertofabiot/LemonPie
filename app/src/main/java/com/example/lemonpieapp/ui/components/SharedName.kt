package com.example.lemonpieapp.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.example.lemonpieapp.ui.theme.Motion

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** La pantalla, o la parte de ella, que está entrando o saliendo. */
val LocalPageScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** El nombre tocado en una lista viaja y crece hasta ser el título de la pantalla siguiente. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedName(key: String?): Modifier {
    val shared = LocalSharedScope.current
    val page = LocalPageScope.current
    if (key == null || shared == null || page == null) return this
    return with(shared) {
        this@sharedName.sharedBounds(
            rememberSharedContentState(key),
            page,
            enter = fadeIn(Motion.quick()),
            exit = fadeOut(Motion.quick()),
            boundsTransform = { _, _ -> Motion.settle() },
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(ContentScale.FillWidth, Alignment.CenterStart)
        )
    }
}
