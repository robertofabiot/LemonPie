package com.example.lemonpieapp.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private class Last<T>(var value: T?)

/** El último valor que no fue null. Sirve para que algo siga dibujado mientras se va. */
@Composable
fun <T : Any> rememberLast(value: T?): T? {
    val last = remember { Last(value) }
    if (value != null) last.value = value
    return last.value
}
