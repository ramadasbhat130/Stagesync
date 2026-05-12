package `in`.snapdreams.stagesync.ui.screens.organizers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import `in`.snapdreams.stagesync.data.model.Organizer
import `in`.snapdreams.stagesync.ui.components.*
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import `in`.snapdreams.stagesync.viewmodel.OrganizerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizersScreen(vm: OrganizerViewModel, concertVM: ConcertViewModel) {
    val organizers by vm.organizers.collectAsState()
    val isLoading  by vm.isLoading.collectAsState()
    val concerts   by concertVM.state.collectAsState()
    var showSheet  by remember { mutableStateOf(false) }
    var editOrg    by remember { mutableStateOf<Organizer?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editOrg = null; showSheet = true },
                containerColor = Gold
            ) {
                Icon(Icons.Default.Add, "Add Organizer",
                    tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { vm.load() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            if (organizers.isEmpty() && !isLoading) {
                EmptyState(Icons.Default.People, "No organizers yet")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { SectionHeader("Organizers", organizers.size) }

                    items(organizers, key = { it.id }) { org ->
                        OrganizerCard(
                            organizer = org,
                            onEdit    = { editOrg = org; showSheet = true },
                            onDelete  = { vm.delete(org.id) }
                        )
                    }

                    // Concert history for all organizers
                    item {
                        Spacer(Modifier.height(8.dp))
                        SectionHeader("Concert History", concerts.totalCount)
                    }

                    items(
                        concerts.concerts.sortedByDescending { it.concertDate },
                        key = { "hist_${it.id}" }
                    ) { c ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialsAvatar(c.artist, 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.artist,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold)
                                    Text(
                                        "${formatDate(c.concertDate)} · ${c.city}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (c.organizerName != null)
                                        Text(c.organizerName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Gold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    PaymentBadge(c.paymentStatus)
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatMoney(c.amountAgreed),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showSheet) {
        OrganizerFormSheet(
            organizer = editOrg,
            onSave    = { org, id -> vm.save(org, id, { showSheet = false }, {}) },
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
fun OrganizerCard(organizer: Organizer, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDlg by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Gold left accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(Gold, Sapphire)
                        )
                    )
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(organizer.name, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(organizer.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold)
                        if (organizer.contact != null)
                            Text(organizer.contact,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Edit, "Edit",
                            modifier = Modifier.size(18.dp), tint = Gold)
                    }
                    IconButton(onClick = { showDeleteDlg = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, "Delete",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Contact details
                if (organizer.email != null)
                    OrgDetailRow(Icons.Default.Email, organizer.email)
                if (organizer.phone != null)
                    OrgDetailRow(Icons.Default.Phone, organizer.phone)
                if (organizer.city != null)
                    OrgDetailRow(Icons.Default.LocationOn, organizer.city)

                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))

                // Stats row
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    OrgStat("Shows",   "${organizer.concertCount}")
                    OrgStat("Agreed",  formatMoney(organizer.totalAgreed))
                    OrgStat("Paid",    formatMoney(organizer.totalPaid), Emerald)
                    val bal = organizer.totalAgreed - organizer.totalPaid
                    if (bal > 0) OrgStat("Due", formatMoney(bal), Ruby)
                }
            }
        }
    }

    if (showDeleteDlg) {
        AlertDialog(
            onDismissRequest = { showDeleteDlg = false },
            title = { Text("Delete Organizer?") },
            text  = { Text("Remove \"${organizer.name}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDlg = false; onDelete() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDlg = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun OrgDetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(icon, null, modifier = Modifier.size(13.dp), tint = Gold)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun OrgStat(label: String, value: String,
            color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp)
        Text(value, style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
