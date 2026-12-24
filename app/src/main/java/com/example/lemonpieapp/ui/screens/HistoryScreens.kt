package com.example.lemonpieapp.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lemonpieapp.ui.components.ListRow
import com.example.lemonpieapp.ui.components.Page
import com.example.lemonpieapp.ui.components.PageFade
import com.example.lemonpieapp.ui.components.SoftText
import com.example.lemonpieapp.ui.components.TabTitle
import com.example.lemonpieapp.ui.formatDay
import com.example.lemonpieapp.ui.formatMonth
import com.example.lemonpieapp.ui.viewmodels.HistoryViewModel

/** Los entrenamientos hechos. El mes en curso no lleva título: se da por entendido. */
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val months by viewModel.months.collectAsState()
    Page(hasTabs = true) {
        TabTitle("Historial")
        if (months?.isEmpty() == true) SoftText("Aquí van a aparecer tus entrenamientos.", Modifier.padding(top = 8.dp))
        val thisMonth = formatMonth(System.currentTimeMillis())
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 16.dp, bottom = PageFade)) {
            months.orEmpty().forEach { (month, workouts) ->
                if (month != thisMonth) item(month) { SoftText(month, Modifier.animateItem().padding(top = 28.dp, bottom = 4.dp)) }
                items(workouts, key = { it.id }) { workout ->
                    ListRow(workout.routineName, Modifier.animateItem(), formatDay(workout.startedAt))
                }
            }
        }
    }
}
