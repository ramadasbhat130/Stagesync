package `in`.snapdreams.stagesync.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.data.model.Organizer
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.ui.screens.concerts.ConcertFormSheet
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: ConcertViewModel) {
    val state by vm.state.collectAsState()
    val calConcerts by vm.calendarConcerts.collectAsState()
    val allOrganizers by vm.allOrganizers.collectAsState()
    var calYear  by remember { mutableStateOf(LocalDate.now().year) }
    var calMonth by remember { mutableStateOf(LocalDate.now().monthValue) }
    var showConcertSheet by remember { mutableStateOf(false) }
    var editConcert by remember { mutableStateOf<Concert?>(null) }

    LaunchedEffect(calYear, calMonth) { vm.loadCalendar(calYear, calMonth) }

    val concerts  = state.concerts
    val agreed    = concerts.sumOf { it.amountAgreed }
    val paid      = concerts.sumOf { it.amountPaid }
    val balance   = agreed - paid
    val upcoming  = concerts.filter { it.concertDate >= LocalDate.now().toString() }
        .sortedBy { it.concertDate }

    PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = { vm.refresh() }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Grid
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Total Concerts", "${state.totalCount}", "all time",
                        Icons.Default.MusicNote, Gold, GoldLight, Modifier.weight(1f))
                    StatCard("Received", formatMoney(paid), "cleared",
                        Icons.Default.CheckCircle, Emerald, EmeraldLight, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Total Agreed", formatMoney(agreed), "cumulative",
                        Icons.Default.CurrencyRupee, Sapphire, SapphireLight, Modifier.weight(1f))
                    StatCard("Balance Due", formatMoney(balance), "outstanding",
                        Icons.Default.Warning, Ruby, RubyLight, Modifier.weight(1f))
                }
            }

            // Upcoming strip
            if (upcoming.isNotEmpty()) {
                item { SectionHeader("Upcoming Events", upcoming.size) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(upcoming.take(10)) { c ->
                            UpcomingConcertCard(c, onClick = { editConcert = c; showConcertSheet = true })
                        }
                    }
                }
            }

            // Calendar
            item { SectionHeader("Calendar — ${monthName(calMonth)} $calYear") }
            item {
                CalendarCard(
                    year = calYear, month = calMonth,
                    concerts = calConcerts,
                    onPrev = {
                        if (calMonth == 1) { calMonth = 12; calYear-- } else calMonth--
                    },
                    onNext = {
                        if (calMonth == 12) { calMonth = 1; calYear++ } else calMonth++
                    },
                    onToday = { calYear = LocalDate.now().year; calMonth = LocalDate.now().monthValue }
                )
            }

            // Recent concerts
            item { SectionHeader("Recent Concerts") }
            items(concerts.take(8)) { c ->
                RecentConcertRow(c,
                    onEdit   = { editConcert = c; showConcertSheet = true },
                    onDelete = { vm.deleteConcert(c.id) }
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showConcertSheet) {
        ConcertFormSheet(
            concert  = editConcert,
            organizers = allOrganizers,
            onSave   = { c, id -> vm.saveConcert(c, id, { showConcertSheet = false }, {}) },
            onDelete = { id -> vm.deleteConcert(id) { showConcertSheet = false } },
            onDismiss = { showConcertSheet = false }
        )
    }
}

@Composable
fun RecentConcertRow(c: Concert, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(c.artist, 42)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(c.artist, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${formatDate(c.concertDate)} · ${c.city}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (c.organizerName != null)
                    Text(c.organizerName, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                PaymentBadge(c.paymentStatus)
                Spacer(Modifier.height(4.dp))
                Text(formatMoney(c.amountAgreed), style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, "Edit", modifier = Modifier.size(16.dp), tint = Gold)
                }
                IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Delete", modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Concert?") },
            text  = { Text("Remove ${c.artist} on ${formatDate(c.concertDate)}? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CalendarCard(year: Int, month: Int, concerts: List<Concert>,
                 onPrev: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    val concertMap = concerts.groupBy { it.concertDate }
    val ym         = YearMonth.of(year, month)
    val firstDay   = ym.atDay(1).dayOfWeek.value % 7  // Sun=0
    val daysInMonth= ym.lengthOfMonth()
    val today      = LocalDate.now().toString()
    val statusColors = mapOf(
        "paid" to Emerald, "partial" to Teal, "pending" to Amber, "overdue" to Ruby
    )

    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft, "Prev") }
                Text("${monthName(month)} $year", modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = onToday) { Text("Today", color = Gold) }
                IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, "Next") }
            }
            // DOW headers
            Row {
                listOf("S","M","T","W","T","F","S").forEach {
                    Text(it, modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            // Days grid
            val totalCells = firstDay + daysInMonth
            val rows = (totalCells + 6) / 7
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0..6) {
                        val cellIndex = row * 7 + col
                        val day = cellIndex - firstDay + 1
                        val dateStr = if (day in 1..daysInMonth)
                            "$year-${month.toString().padStart(2,'0')}-${day.toString().padStart(2,'0')}" else ""
                        val dayEvents = concertMap[dateStr] ?: emptyList()
                        val isToday  = dateStr == today

                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                                .then(if (isToday) Modifier.background(GoldLight, RoundedCornerShape(8.dp)) else Modifier),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            if (day in 1..daysInMonth) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Normal,
                                        color = if (isToday) GoldDark else MaterialTheme.colorScheme.onSurface)
                                    dayEvents.take(2).forEach { e ->
                                        val dotColor = statusColors[e.paymentStatus] ?: Amber
                                        Box(modifier = Modifier.fillMaxWidth().height(4.dp)
                                            .padding(horizontal = 1.dp)
                                            .background(dotColor, RoundedCornerShape(2.dp)))
                                        Spacer(Modifier.height(1.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun monthName(m: Int) = listOf("","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")[m]
