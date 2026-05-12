package `in`.snapdreams.stagesync.ui.screens.travel

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import `in`.snapdreams.stagesync.data.model.TravelPlan
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import `in`.snapdreams.stagesync.viewmodel.TravelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelScreen(vm: TravelViewModel, concertVM: ConcertViewModel) {
    val travels    by vm.travels.collectAsState()
    val isLoading  by vm.isLoading.collectAsState()
    val concerts   by concertVM.state.collectAsState()
    var filter     by remember { mutableStateOf("all") }
    var showSheet  by remember { mutableStateOf(false) }
    var editTravel by remember { mutableStateOf<TravelPlan?>(null) }

    val filtered = when (filter) {
        "planning"  -> travels.filter { it.status == "planning" }
        "confirmed" -> travels.filter { it.status == "confirmed" }
        "completed" -> travels.filter { it.status == "completed" }
        else        -> travels
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { editTravel = null; showSheet = true },
                containerColor = Gold) {
                Icon(Icons.Default.Add, "Add Travel", tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filter chips
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("all","planning","confirmed","completed")) { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f },
                        label = { Text(f.replaceFirstChar { it.uppercase() }) })
                }
            }

            PullToRefreshBox(isRefreshing = isLoading, onRefresh = { vm.load() },
                modifier = Modifier.weight(1f)) {
                if (filtered.isEmpty()) {
                    EmptyState(Icons.Default.Flight, "No travel plans yet")
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filtered, key = { it.id }) { t ->
                            TravelCard(
                                travel  = t,
                                onEdit  = { editTravel = t; showSheet = true },
                                onDelete = { vm.delete(t.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        TravelFormSheet(
            travel    = editTravel,
            concerts  = concerts.concerts,
            onSave    = { t, id -> vm.save(t, id, { showSheet = false }, {}) },
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
fun TravelCard(travel: TravelPlan, onEdit: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    var showDeleteDlg by remember { mutableStateOf(false) }

    val stripeColor = when (travel.travelMode) {
        "transit"   -> Emerald
        "walking"   -> Amber
        "bicycling" -> Violet
        else        -> Sapphire  // driving
    }
    val modeIcon = when (travel.travelMode) {
        "transit"   -> Icons.Default.DirectionsBus
        "walking"   -> Icons.Default.DirectionsWalk
        "bicycling" -> Icons.Default.DirectionsBike
        else        -> Icons.Default.DirectionsCar
    }
    val statusColor = when (travel.status) {
        "confirmed" -> Emerald
        "completed" -> Gold
        else        -> Sapphire
    }

    Card(shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            // Stripe
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(stripeColor))

            Column(modifier = Modifier.padding(14.dp)) {
                // Header row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(travel.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (travel.artist != null)
                            Text("${travel.artist} · ${formatDate(travel.concertDate ?: "")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(50), color = stripeColor.copy(alpha = 0.15f)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(modeIcon, null, modifier = Modifier.size(13.dp), tint = stripeColor)
                            Spacer(Modifier.width(4.dp))
                            Text(travel.travelMode.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall, color = stripeColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                // Route
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RadioButtonChecked, null,
                                modifier = Modifier.size(14.dp), tint = Emerald)
                            Spacer(Modifier.width(6.dp))
                            Text(travel.origin, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                        Box(modifier = Modifier
                            .padding(start = 6.dp)
                            .width(2.dp)
                            .height(12.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null,
                                modifier = Modifier.size(14.dp), tint = Ruby)
                            Spacer(Modifier.width(6.dp))
                            Text(travel.destination, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Distance / Duration
                if (travel.distanceText != null || travel.durationText != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            if (travel.distanceText != null) {
                                Column {
                                    Text("Distance", style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                                    Text(travel.distanceText, style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            if (travel.durationText != null) {
                                Column {
                                    Text("Est. Time", style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                                    Text(travel.durationText, style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }

                // Meta info
                Spacer(Modifier.height(8.dp))
                if (travel.travelDate != null)
                    InfoRow(Icons.Default.CalendarMonth, formatDate(travel.travelDate) +
                            if (travel.travelTime != null) " · ${formatTime(travel.travelTime)}" else "")
                if (travel.flightNumber != null) InfoRow(Icons.Default.Flight, "Flight: ${travel.flightNumber}")
                if (travel.trainNumber != null)  InfoRow(Icons.Default.Train, "Train: ${travel.trainNumber}")
                if (travel.hotelName != null)    InfoRow(Icons.Default.Hotel, travel.hotelName)

                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))

                // Footer actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), color = statusColor.copy(alpha = 0.15f)) {
                        Text(travel.status.replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    // Open in Google Maps
                    OutlinedButton(
                        onClick = {
                            val uri = Uri.parse("https://www.google.com/maps/dir/${Uri.encode(travel.origin)}/${Uri.encode(travel.destination)}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.Map, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Route", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onEdit, modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { showDeleteDlg = true },
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }

    if (showDeleteDlg) {
        AlertDialog(
            onDismissRequest = { showDeleteDlg = false },
            title = { Text("Delete Travel Plan?") },
            text  = { Text("Remove \"${travel.title}\"? This cannot be undone.") },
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
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icon, null, modifier = Modifier.size(13.dp), tint = Gold)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


