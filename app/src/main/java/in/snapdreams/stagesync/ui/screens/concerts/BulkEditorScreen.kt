package `in`.snapdreams.stagesync.ui.screens.concerts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.ui.theme.Gold
import `in`.snapdreams.stagesync.ui.theme.Emerald
import `in`.snapdreams.stagesync.ui.theme.Ruby
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class BulkRow(
    val id: Int = 0,
    var artist: String = "",
    var date: String = "",
    var time: String = "",
    var city: String = "",
    var venue: String = "",
    var orgName: String = "",
    var type: String = "Live Concert",
    var agreed: String = "0",
    var paid: String = "0",
    var status: String = "pending",
    var notes: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkEditorScreen(vm: ConcertViewModel) {
    val state by vm.state.collectAsState()
    var rows by remember { mutableStateOf(listOf(BulkRow(), BulkRow(), BulkRow())) }
    var resultMsg by remember { mutableStateOf("") }
    var resultOk  by remember { mutableStateOf(true) }
    var isSaving  by remember { mutableStateOf(false) }

    var pickerRowIdx by remember { mutableIntStateOf(-1) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        // ... (Toolbar remains same)
        Surface(shadowElevation = 2.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { rows = rows + BulkRow() }, modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                    Text("Add Row", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { rows = rows + List(5) { BulkRow() } }, modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Text("+ 5 Rows", fontSize = 12.sp)
                }
                OutlinedButton(onClick = {
                    rows = state.concerts.map { c ->
                        BulkRow(id = c.id, artist = c.artist, date = c.concertDate,
                            time = c.concertTime?.take(5) ?: "", city = c.city,
                            venue = c.venue ?: "", orgName = c.organizerName ?: "",
                            type = c.concertType, agreed = c.amountAgreed.toString(),
                            paid = c.amountPaid.toString(), status = c.paymentStatus,
                            notes = c.notes ?: "")
                    }.ifEmpty { listOf(BulkRow()) }
                }, modifier = Modifier.height(36.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Icon(Icons.Default.Download, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                    Text("Load", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { rows = listOf(BulkRow()) }, modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Text("Clear", fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("${rows.size} rows", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Result message
        if (resultMsg.isNotEmpty()) {
            Surface(color = if (resultOk) Emerald.copy(alpha = 0.15f) else Ruby.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(8.dp)) {
                Text(resultMsg, modifier = Modifier.padding(12.dp),
                    color = if (resultOk) Emerald else Ruby,
                    style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
        }

        // Rows
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)) {
            itemsIndexed(rows) { idx, row ->
                BulkRowCard(
                    index = idx + 1,
                    row   = row,
                    onChange = { updated -> rows = rows.toMutableList().also { it[idx] = updated } },
                    onRemove = { rows = rows.toMutableList().also { it.removeAt(idx) } },
                    onPickDate = { pickerRowIdx = idx; showDatePicker = true },
                    onPickTime = { pickerRowIdx = idx; showTimePicker = true }
                )
            }
        }

        // Save button
        Surface(shadowElevation = 4.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        val valid = rows.filter { it.artist.isNotBlank() && it.date.isNotBlank() && it.city.isNotBlank() }
                        if (valid.isEmpty()) { resultMsg = "No valid rows (artist, date, city required)"; resultOk = false; return@Button }
                        isSaving = true
                        val concerts = valid.map { r ->
                            Concert(id = r.id, artist = r.artist, organizerName = r.orgName.ifBlank { null },
                                concertDate = r.date, concertTime = r.time.ifBlank { null },
                                city = r.city, venue = r.venue.ifBlank { null },
                                concertType = r.type,
                                amountAgreed = r.agreed.toDoubleOrNull() ?: 0.0,
                                amountPaid = r.paid.toDoubleOrNull() ?: 0.0,
                                paymentStatus = r.status, notes = r.notes.ifBlank { null })
                        }
                        vm.bulkSave(concerts) { saved, errors ->
                            isSaving = false
                            resultOk = errors.isEmpty()
                            resultMsg = "✓ $saved saved${if (errors.isNotEmpty()) " · ${errors.size} errors" else ""}"
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    if (isSaving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else { Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("Save All Concerts", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    if (showDatePicker && pickerRowIdx != -1) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = try {
                LocalDate.parse(rows[pickerRowIdx].date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val newDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
                        rows = rows.toMutableList().also { it[pickerRowIdx] = it[pickerRowIdx].copy(date = newDate) }
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker && pickerRowIdx != -1) {
        val currentTime = try { LocalTime.parse(rows[pickerRowIdx].time) } catch (_: Exception) { LocalTime.now() }
        val timePickerState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val newTime = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                    rows = rows.toMutableList().also { it[pickerRowIdx] = it[pickerRowIdx].copy(time = newTime) }
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
fun BulkRowCard(
    index: Int,
    row: BulkRow,
    onChange: (BulkRow) -> Unit,
    onRemove: () -> Unit,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = Gold.copy(alpha = 0.1f)) {
                    Text("ROW #$index${if (row.id > 0) " (ID:${row.id})" else ""}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall, color = Gold, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, "Remove", modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                }
            }
            Spacer(Modifier.height(12.dp))

            // Artist & Organizer
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = row.artist, onValueChange = { onChange(row.copy(artist = it)) },
                    label = { Text("Artist *", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = row.orgName, onValueChange = { onChange(row.copy(orgName = it)) },
                    label = { Text("Organizer", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(10.dp))

            // Date & Time (Clickable)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = row.date, onValueChange = { },
                        label = { Text("Date *", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp), tint = Gold) },
                        modifier = Modifier.fillMaxWidth(), readOnly = true,
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                    Box(modifier = Modifier.matchParentSize().clickable(onClick = onPickDate))
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = row.time, onValueChange = { },
                        label = { Text("Time", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Schedule, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth(), readOnly = true,
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                    Box(modifier = Modifier.matchParentSize().clickable(onClick = onPickTime))
                }
            }
            Spacer(Modifier.height(10.dp))

            // City & Venue
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = row.city, onValueChange = { onChange(row.copy(city = it)) },
                    label = { Text("City *", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = row.venue, onValueChange = { onChange(row.copy(venue = it)) },
                    label = { Text("Venue", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(10.dp))

            // Agreed & Paid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = row.agreed, onValueChange = { onChange(row.copy(agreed = it)) },
                    label = { Text("Agreed ₹", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = row.paid, onValueChange = { onChange(row.copy(paid = it)) },
                    label = { Text("Paid ₹", fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

