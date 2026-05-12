package `in`.snapdreams.stagesync.ui.screens.concerts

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConcertsScreen(vm: ConcertViewModel) {
    val state by vm.state.collectAsState()
    val organizers by vm.allOrganizers.collectAsState()
    var showSheet  by remember { mutableStateOf(false) }
    var editConcert by remember { mutableStateOf<Concert?>(null) }
    var searchText by remember { mutableStateOf("") }

    val statusFilters = listOf("all","pending","partial","paid","overdue")
    val sortOptions   = listOf("concert_date","artist","city","amount_agreed","payment_status")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editConcert = null; showSheet = true },
                containerColor = Gold) {
                Icon(Icons.Default.Add, "Add Concert", tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search bar
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it; vm.setSearch(it) },
                label = { Text("Search concerts…") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchText.isNotEmpty())
                        IconButton(onClick = { searchText = ""; vm.setSearch("") }) {
                            Icon(Icons.Default.Clear, null)
                        }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // Status filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(statusFilters) { s ->
                    FilterChip(
                        selected = state.statusFilter == (if (s == "all") "" else s),
                        onClick  = { vm.setStatusFilter(if (s == "all") "" else s) },
                        label    = { Text(s.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            // Sort row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                item { Text("Sort:", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(sortOptions) { key ->
                    val label = key.replace("_"," ").split(" ")
                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    FilterChip(
                        selected = state.sortKey == key,
                        onClick  = { vm.setSort(key) },
                        label    = { Text(label, fontSize = 11.sp) },
                        trailingIcon = if (state.sortKey == key) {{
                            Icon(if (state.sortDir == "DESC") Icons.Default.ArrowDownward
                                 else Icons.Default.ArrowUpward, null, modifier = Modifier.size(14.dp))
                        }} else null
                    )
                }
            }

            // Count
            Text("${state.totalCount} concerts", modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace)

            PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = { vm.refresh() },
                modifier = Modifier.weight(1f)) {
                if (state.concerts.isEmpty() && !state.isLoading) {
                    EmptyState(Icons.Default.MusicNote, "No concerts found")
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.concerts, key = { it.id }) { c ->
                            ConcertListItem(
                                concert  = c,
                                onEdit   = { editConcert = c; showSheet = true },
                                onDelete = { vm.deleteConcert(c.id) }
                            )
                        }
                        // Pagination
                        if (state.totalPages > 1) {
                            item {
                                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = { vm.loadConcerts(state.currentPage - 1) },
                                        enabled = state.currentPage > 1) { Text("‹ Prev") }
                                    Text("${state.currentPage} / ${state.totalPages}",
                                        modifier = Modifier.align(Alignment.CenterVertically))
                                    TextButton(onClick = { vm.loadConcerts(state.currentPage + 1) },
                                        enabled = state.currentPage < state.totalPages) { Text("Next ›") }
                                }
                            }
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

@Composable
fun ConcertListItem(concert: Concert, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDlg by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(concert.artist, 44)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(concert.artist, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(concert.concertType, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PaymentBadge(concert.paymentStatus)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfoChip(Icons.Default.CalendarMonth, formatDate(concert.concertDate) +
                        if (concert.concertTime != null) " · ${formatTime(concert.concertTime)}" else "")
                InfoChip(Icons.Default.LocationOn, concert.city)
            }
            if (concert.organizerName != null) {
                Spacer(Modifier.height(4.dp))
                InfoChip(Icons.Default.People, concert.organizerName)
            }
            Spacer(Modifier.height(10.dp))
            // Amounts row
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                AmountInfo("Agreed", concert.amountAgreed)
                AmountInfo("Paid", concert.amountPaid, Emerald)
                AmountInfo("Balance", concert.balance, if (concert.balance > 0) Ruby else Emerald)
            }
            Spacer(Modifier.height(8.dp))
            PaymentProgress(concert.paymentPercent)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onEdit,
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp)) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { showDeleteDlg = true },
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Delete", fontSize = 12.sp)
                }
            }
        }
    }
    if (showDeleteDlg) {
        AlertDialog(
            onDismissRequest = { showDeleteDlg = false },
            title = { Text("Delete Concert?") },
            text  = { Text("Remove ${concert.artist} on ${formatDate(concert.concertDate)}?") },
            confirmButton = {
                TextButton(onClick = { showDeleteDlg = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDlg = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(13.dp), tint = Gold)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AmountInfo(label: String, amount: Double, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp)
        Text(formatMoney(amount), style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = color)
    }
}
