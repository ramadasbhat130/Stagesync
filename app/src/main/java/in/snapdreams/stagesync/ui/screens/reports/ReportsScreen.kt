package `in`.snapdreams.stagesync.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel

@Composable
fun ReportsScreen(vm: ConcertViewModel) {
    val state    by vm.state.collectAsState()
    val concerts = state.concerts
    val agreed   = concerts.sumOf { it.amountAgreed }
    val paid     = concerts.sumOf { it.amountPaid }
    val balance  = agreed - paid
    val rate     = if (agreed > 0) ((paid / agreed) * 100).toInt() else 0
    val settled  = concerts.count { it.paymentStatus == "paid" }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Stats grid
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total Concerts", "${state.totalCount}", "all time",
                    Icons.Default.MusicNote, Gold, GoldLight, Modifier.weight(1f))
                StatCard("Total Agreed", formatMoney(agreed), "cumulative",
                    Icons.Default.CurrencyRupee, Sapphire, SapphireLight, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Collected", formatMoney(paid), "cleared",
                    Icons.Default.CheckCircle, Emerald, EmeraldLight, Modifier.weight(1f))
                StatCard("Balance Due", formatMoney(balance), "outstanding",
                    Icons.Default.Warning, Ruby, RubyLight, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Collection Rate", "$rate%", "of total agreed",
                    Icons.Default.Percent, Violet, Violet.copy(alpha=0.1f), Modifier.weight(1f))
                StatCard("Fully Settled", "$settled", "concerts paid",
                    Icons.Default.CheckCircle, Emerald, EmeraldLight, Modifier.weight(1f))
            }
        }

        // Collection rate bar
        item {
            Card(shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Collection Rate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { rate / 100f },
                            modifier = Modifier.weight(1f).height(12.dp).padding(end = 8.dp),
                            color = Gold, trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text("$rate%", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold, color = Gold, fontFamily = FontFamily.Monospace)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Collected: ${formatMoney(paid)}", style = MaterialTheme.typography.bodySmall, color = Emerald)
                        Text("Pending: ${formatMoney(balance)}", style = MaterialTheme.typography.bodySmall, color = Ruby)
                    }
                }
            }
        }

        // Status breakdown
        item { SectionHeader("Status Breakdown") }
        item {
            Card(shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)) {
                Column {
                    listOf("paid","partial","pending","overdue").forEach { s ->
                        val group = concerts.filter { it.paymentStatus == s }
                        val total = group.sumOf { it.amountAgreed }
                        val sColor = when(s) {
                            "paid" -> Emerald; "partial" -> Teal; "overdue" -> Ruby; else -> Amber
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(50), color = sColor.copy(alpha=0.15f)) {
                                Text(s.replaceFirstChar { it.uppercase() },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall, color = sColor, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.weight(1f))
                            Text("${group.size} concerts", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(16.dp))
                            Text(formatMoney(total), style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                        if (s != "overdue") HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        // Top organizers
        item { SectionHeader("Top Organizers") }
        val orgMap = concerts.groupBy { it.organizerName ?: "—" }
            .mapValues { (_, list) -> Triple(list.size, list.sumOf { it.amountAgreed }, list.sumOf { it.amountPaid }) }
            .entries.sortedByDescending { it.value.second }

        items(orgMap) { (name, data) ->
            val (count, ag, pd) = data
            Card(shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(name, 38)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("$count concert${if(count!=1)"s" else ""}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatMoney(ag), style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("Paid: ${formatMoney(pd)}", style = MaterialTheme.typography.labelSmall,
                            color = Emerald, fontFamily = FontFamily.Monospace)
                        if (ag - pd > 0)
                            Text("Due: ${formatMoney(ag-pd)}", style = MaterialTheme.typography.labelSmall,
                                color = Ruby, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
