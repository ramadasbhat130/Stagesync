package `in`.snapdreams.stagesync.ui.screens.payments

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
import `in`.snapdreams.stagesync.ui.screens.concerts.ConcertFormSheet
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(vm: ConcertViewModel) {
    val state by vm.state.collectAsState()
    val organizers by vm.allOrganizers.collectAsState()
    var filter by remember { mutableStateOf("all") }
    var showSheet by remember { mutableStateOf(false) }
    var editConcert by remember { mutableStateOf<Concert?>(null) }

    val filters = listOf("all", "pending", "partial", "overdue", "paid")

    val filtered = when (filter) {
        "all"  -> state.concerts
        else   -> state.concerts.filter { it.paymentStatus == filter }
    }.sortedByDescending { it.concertDate }

    Column(modifier = Modifier.fillMaxSize()) {
        // Summary cards
        val totalAgreed = filtered.sumOf { it.amountAgreed }
        val totalPaid   = filtered.sumOf { it.amountPaid }
        val totalBalance= filtered.sumOf { it.balance }
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStatCard("Agreed", formatMoney(totalAgreed), Sapphire, Modifier.weight(1f))
            MiniStatCard("Collected", formatMoney(totalPaid), Emerald, Modifier.weight(1f))
            MiniStatCard("Balance", formatMoney(totalBalance), if (totalBalance > 0) Ruby else Emerald, Modifier.weight(1f))
        }

        // Filter chips
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            items(filters) { f ->
                FilterChip(selected = filter == f, onClick = { filter = f },
                    label = { Text(f.replaceFirstChar { it.uppercase() }) })
            }
        }

        Text("${filtered.size} records", modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Monospace)

        PullToRefreshBox(isRefreshing = state.isLoading, onRefresh = { vm.refresh() },
            modifier = Modifier.weight(1f)) {
            if (filtered.isEmpty()) {
                EmptyState(Icons.Default.CurrencyRupee, "No payment records found")
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { c ->
                        PaymentCard(c, onEdit = { editConcert = c; showSheet = true })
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
fun PaymentCard(c: Concert, onEdit: () -> Unit) {
    Card(shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(c.artist, 40)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(c.artist, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(formatDate(c.concertDate), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (c.organizerName != null)
                        Text(c.organizerName, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    PaymentBadge(c.paymentStatus)
                    Spacer(Modifier.height(4.dp))
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, "Edit", modifier = Modifier.size(16.dp), tint = Gold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                PayAmount("Agreed",  c.amountAgreed)
                PayAmount("Paid",    c.amountPaid, Emerald)
                PayAmount("Balance", c.balance, if (c.balance > 0) Ruby else Emerald)
                PayAmount("Pct",     c.paymentPercent.toDouble(), textSuffix = "%")
            }
            Spacer(Modifier.height(8.dp))
            PaymentProgress(c.paymentPercent)
        }
    }
}

@Composable
fun PayAmount(label: String, amount: Double, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface, textSuffix: String = "") {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(if (textSuffix.isEmpty()) formatMoney(amount) else "${amount.toInt()}$textSuffix",
            style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun MiniStatCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(10.dp), modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 9.sp, letterSpacing = 0.5.sp)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold,
                color = color, fontFamily = FontFamily.Default)
        }
    }
}
