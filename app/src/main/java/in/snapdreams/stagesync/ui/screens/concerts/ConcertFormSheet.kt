package `in`.snapdreams.stagesync.ui.screens.concerts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import `in`.snapdreams.stagesync.data.model.Organizer
import `in`.snapdreams.stagesync.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConcertFormSheet(
    concert: Concert?,
    organizers: List<Organizer>,
    onSave: (Concert, Int?) -> Unit,
    onDelete: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = concert != null && concert.id > 0
    var artist       by remember { mutableStateOf(concert?.artist ?: "") }
    var orgName      by remember { mutableStateOf(concert?.organizerName ?: "") }
    var date         by remember { mutableStateOf(concert?.concertDate ?: "") }
    var time         by remember { mutableStateOf(concert?.concertTime?.take(5) ?: "") }
    var city         by remember { mutableStateOf(concert?.city ?: "") }
    var venue        by remember { mutableStateOf(concert?.venue ?: "") }
    var venueAddr    by remember { mutableStateOf(concert?.venueAddress ?: "") }
    var agreed       by remember { mutableStateOf(concert?.amountAgreed?.toString() ?: "0") }
    var paid         by remember { mutableStateOf(concert?.amountPaid?.toString() ?: "0") }
    var status       by remember { mutableStateOf(concert?.paymentStatus ?: "pending") }
    var type         by remember { mutableStateOf(concert?.concertType ?: "Live Concert") }
    var notes        by remember { mutableStateOf(concert?.notes ?: "") }
    var errorMsg     by remember { mutableStateOf("") }
    var showDeleteDlg by remember { mutableStateOf(false) }
    var orgExpanded  by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val statuses = listOf("pending","partial","paid","overdue")
    val types    = listOf("Live Concert","Private Event","Corporate Show","Festival","Virtual")

    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).padding(bottom = 32.dp)) {

            // Handle
            Box(modifier = Modifier.width(40.dp).height(4.dp).align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp))

            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(if (isEdit) "Edit Concert" else "Add Concert",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (isEdit) {
                    IconButton(onClick = { showDeleteDlg = true }) {
                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            if (errorMsg.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(8.dp), color = RubyLight) {
                    Text(errorMsg, modifier = Modifier.fillMaxWidth().padding(12.dp),
                        color = Ruby, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }

            // Artist
            OutlinedTextField(value = artist, onValueChange = { artist = it },
                label = { Text("Artist *") },
                leadingIcon = { Icon(Icons.Default.Star, null, tint = Gold) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(12.dp))

            // Organizer
            ExposedDropdownMenuBox(expanded = orgExpanded, onExpandedChange = { orgExpanded = it }) {
                OutlinedTextField(value = orgName, onValueChange = { orgName = it },
                    label = { Text("Organizer") },
                    leadingIcon = { Icon(Icons.Default.People, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = orgExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), singleLine = true)
                if (organizers.isNotEmpty()) {
                    ExposedDropdownMenu(expanded = orgExpanded, onDismissRequest = { orgExpanded = false }) {
                        organizers.filter { it.name.contains(orgName, ignoreCase = true) }.forEach { o ->
                            DropdownMenuItem(text = { Text(o.name) }, onClick = { orgName = o.name; orgExpanded = false })
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Date + Time
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = date, onValueChange = { },
                        label = { Text("Date *", maxLines = 1) },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = Gold) },
                        modifier = Modifier.fillMaxWidth(), readOnly = true, singleLine = true)
                    // Transparent layer to catch clicks
                    Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = time, onValueChange = { },
                        label = { Text("Time", maxLines = 1) },
                        leadingIcon = { Icon(Icons.Default.Schedule, null) },
                        modifier = Modifier.fillMaxWidth(), readOnly = true, singleLine = true)
                    Box(modifier = Modifier.matchParentSize().clickable { showTimePicker = true })
                }
            }
            Spacer(Modifier.height(12.dp))

            // City + Venue
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = city, onValueChange = { city = it },
                    label = { Text("City *") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Gold) },
                    modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = venue, onValueChange = { venue = it },
                    label = { Text("Venue") },
                    leadingIcon = { Icon(Icons.Default.LocationCity, null) },
                    modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = venueAddr, onValueChange = { venueAddr = it },
                label = { Text("Venue Address") },
                leadingIcon = { Icon(Icons.Default.Map, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(12.dp))

            // Amounts
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = agreed, onValueChange = { agreed = it },
                    label = { Text("Agreed ₹") },
                    leadingIcon = { Icon(Icons.Default.CurrencyRupee, null, tint = Sapphire) },
                    modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = paid, onValueChange = { paid = it },
                    label = { Text("Paid ₹") },
                    leadingIcon = { Icon(Icons.Default.CurrencyRupee, null, tint = Emerald) },
                    modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(Modifier.height(12.dp))

            // Status + Type dropdowns
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it },
                    modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = status.replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        label = { Text("Status") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        statuses.forEach { s ->
                            DropdownMenuItem(text = { Text(s.replaceFirstChar { it.uppercase() }) },
                                onClick = { status = s; statusExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it },
                    modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = type, onValueChange = {}, label = { Text("Type") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        types.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = { type = t; typeExpanded = false })
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = notes, onValueChange = { notes = it },
                label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Spacer(Modifier.height(20.dp))

            // Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(
                    onClick = {
                        errorMsg = ""
                        if (artist.isBlank()) { errorMsg = "Artist name required"; return@Button }
                        if (date.isBlank()) { errorMsg = "Date required"; return@Button }
                        if (city.isBlank()) { errorMsg = "City required"; return@Button }
                        val ag = agreed.toDoubleOrNull() ?: 0.0
                        val pd = paid.toDoubleOrNull() ?: 0.0
                        if (pd > ag && ag > 0) { errorMsg = "Paid cannot exceed agreed"; return@Button }
                        val c = Concert(
                            id = concert?.id ?: 0,
                            artist = artist.trim(), organizerName = orgName.trim().ifBlank { null },
                            concertDate = date.trim(), concertTime = time.trim().ifBlank { null },
                            city = city.trim(), venue = venue.trim().ifBlank { null },
                            venueAddress = venueAddr.trim().ifBlank { null },
                            amountAgreed = ag, amountPaid = pd,
                            paymentStatus = status, concertType = type,
                            notes = notes.trim().ifBlank { null }
                        )
                        onSave(c, if (isEdit) concert!!.id else null)
                    },
                    modifier = Modifier.weight(2f),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Concert", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = try {
                LocalDate.parse(date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val currentTime = try { LocalTime.parse(time) } catch (e: Exception) { LocalTime.now() }
        val timePickerState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    time = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }

    if (showDeleteDlg && concert != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDlg = false },
            title = { Text("Delete Concert?") },
            text  = { Text("Remove ${concert.artist} on ${concert.concertDate}? Cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDlg = false; onDelete(concert.id); onDismiss() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDlg = false }) { Text("Cancel") } }
        )
    }
}
