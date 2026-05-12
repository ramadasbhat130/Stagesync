package `in`.snapdreams.stagesync.ui.screens.concerts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(vm: ConcertViewModel) {
    val state      by vm.state.collectAsState()
    val organizers by vm.allOrganizers.collectAsState()
    var filter     by remember { mutableStateOf("all") }
    var showSheet  by remember { mutableStateOf(false) }
    var editConcert by remember { mutableStateOf<Concert?>(null) }

    val today   = LocalDate.now()
    val upcoming = state.concerts.filter { it.concertDate >= today.toString() }
        .sortedBy { it.concertDate }

    val filtered = when (filter) {
        "week"  -> upcoming.filter { daysUntil(it.concertDate) <= 7 }
        "month" -> upcoming.filter {
            val d = LocalDate.parse(it.concertDate)
            d.month == today.month && d.year == today.year
        }
        "year"  -> upcoming.filter { LocalDate.parse(it.concertDate).year == today.year }
        else    -> upcoming
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editConcert = null; showSheet = true },
                containerColor = `in`.snapdreams.stagesync.ui.theme.Gold) {
                Icon(Icons.Default.Add, "Add", tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filter chips
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("all","week","month","year").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f },
                        label = { Text(f.replaceFirstChar { it.uppercase() }) })
                }
            }
            SectionHeader("Upcoming Concerts", filtered.size)

            PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = { vm.refresh() },
                modifier = Modifier.weight(1f)) {
                if (filtered.isEmpty()) {
                    EmptyState(Icons.Default.CalendarMonth, "No upcoming concerts")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 280.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { c ->
                            UpcomingConcertCard(c, onClick = { editConcert = c; showSheet = true })
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ConcertFormSheet(
            concert    = editConcert,
            organizers = organizers,
            onSave     = { c, id -> vm.saveConcert(c, id, { showSheet = false }, {}) },
            onDelete   = { id -> vm.deleteConcert(id) { showSheet = false } },
            onDismiss  = { showSheet = false }
        )
    }
}
