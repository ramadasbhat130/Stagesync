package `in`.snapdreams.stagesync.ui.screens.travel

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.data.model.TravelPlan
import `in`.snapdreams.stagesync.ui.components.formatDate
import `in`.snapdreams.stagesync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelFormSheet(
    travel: TravelPlan?,
    concerts: List<Concert>,
    onSave: (TravelPlan, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = travel != null && travel.id > 0

    var title       by remember { mutableStateOf(travel?.title ?: "") }
    var concertId   by remember { mutableStateOf(travel?.concertId) }
    var travelDate  by remember { mutableStateOf(travel?.travelDate ?: "") }
    var travelTime  by remember { mutableStateOf(travel?.travelTime?.take(5) ?: "") }
    var origin      by remember { mutableStateOf(travel?.origin ?: "") }
    var destination by remember { mutableStateOf(travel?.destination ?: "") }
    var mode        by remember { mutableStateOf(travel?.travelMode ?: "driving") }
    var distText    by remember { mutableStateOf(travel?.distanceText ?: "") }
    var durText     by remember { mutableStateOf(travel?.durationText ?: "") }
    var hotelName   by remember { mutableStateOf(travel?.hotelName ?: "") }
    var hotelAddr   by remember { mutableStateOf(travel?.hotelAddress ?: "") }
    var flightNo    by remember { mutableStateOf(travel?.flightNumber ?: "") }
    var trainNo     by remember { mutableStateOf(travel?.trainNumber ?: "") }
    var status      by remember { mutableStateOf(travel?.status ?: "planning") }
    var notes       by remember { mutableStateOf(travel?.notes ?: "") }
    var errorMsg    by remember { mutableStateOf("") }

    var modeExpanded    by remember { mutableStateOf(false) }
    var statusExpanded  by remember { mutableStateOf(false) }
    var concertExpanded by remember { mutableStateOf(false) }

    val modes    = listOf("driving","transit","walking","bicycling")
    val statuses = listOf("planning","confirmed","completed")

    // Pre-fill from linked concert
    fun prefillFromConcert(cid: Int?) {
        if (cid == null) return
        val c = concerts.find { it.id == cid } ?: return
        if (title.isBlank()) title = "Travel to ${c.artist} — ${c.city}"
        if (destination.isBlank()) destination = c.venueAddress ?: c.venue ?: c.city
        if (travelDate.isBlank()) travelDate = c.concertDate
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isEdit) "Edit Travel Plan" else "Add Travel Plan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close") }
            }
            Spacer(Modifier.height(16.dp))

            if (errorMsg.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(8.dp), color = RubyLight) {
                    Text(
                        errorMsg,
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        color = Ruby,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // Title
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Plan Title *") },
                leadingIcon = { Icon(Icons.Default.Title, null, tint = Gold) },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            // Linked Concert
            ExposedDropdownMenuBox(
                expanded = concertExpanded,
                onExpandedChange = { concertExpanded = it }
            ) {
                val selectedConcert = concerts.find { it.id == concertId }
                OutlinedTextField(
                    value = if (selectedConcert != null)
                        "${selectedConcert.artist} — ${formatDate(selectedConcert.concertDate)}"
                    else "— None —",
                    onValueChange = {},
                    label = { Text("Linked Concert (optional)") },
                    leadingIcon = { Icon(Icons.Default.MusicNote, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = concertExpanded) },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = concertExpanded,
                    onDismissRequest = { concertExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("— None —") },
                        onClick = { concertId = null; concertExpanded = false }
                    )
                    concerts.sortedByDescending { it.concertDate }.forEach { c ->
                        DropdownMenuItem(
                            text = { Text("${c.artist} — ${formatDate(c.concertDate)} — ${c.city}") },
                            onClick = {
                                concertId = c.id
                                concertExpanded = false
                                prefillFromConcert(c.id)
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Date + Time + Mode
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = travelDate, onValueChange = { travelDate = it },
                    label = { Text("Travel Date") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = Gold) },
                    modifier = Modifier.weight(2f), singleLine = true,
                    placeholder = { Text("YYYY-MM-DD") }
                )
                OutlinedTextField(
                    value = travelTime, onValueChange = { travelTime = it },
                    label = { Text("Time") },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("HH:MM") }
                )
            }
            Spacer(Modifier.height(12.dp))

            // Travel mode
            ExposedDropdownMenuBox(expanded = modeExpanded, onExpandedChange = { modeExpanded = it }) {
                OutlinedTextField(
                    value = mode.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    label = { Text("Travel Mode") },
                    leadingIcon = {
                        Icon(
                            when (mode) {
                                "transit" -> Icons.Default.DirectionsBus
                                "walking" -> Icons.Default.DirectionsWalk
                                "bicycling" -> Icons.Default.DirectionsBike
                                else -> Icons.Default.DirectionsCar
                            }, null, tint = Gold
                        )
                    },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = modeExpanded, onDismissRequest = { modeExpanded = false }) {
                    modes.forEach { m ->
                        DropdownMenuItem(
                            text = { Text(m.replaceFirstChar { it.uppercase() }) },
                            onClick = { mode = m; modeExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            // Origin + Destination
            OutlinedTextField(
                value = origin, onValueChange = { origin = it },
                label = { Text("Origin *") },
                leadingIcon = { Icon(Icons.Default.RadioButtonChecked, null, tint = Emerald) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("e.g. Bengaluru, Karnataka") }
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = destination, onValueChange = { destination = it },
                label = { Text("Destination *") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Ruby) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("e.g. MMRDA Grounds, Mumbai") }
            )
            Spacer(Modifier.height(12.dp))

            // Distance + Duration
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = distText, onValueChange = { distText = it },
                    label = { Text("Distance") },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("e.g. 960 km") }
                )
                OutlinedTextField(
                    value = durText, onValueChange = { durText = it },
                    label = { Text("Est. Time") },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("e.g. 14 hrs") }
                )
            }

            // Stay & Transport section
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text(
                "Stay & Transport",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hotelName, onValueChange = { hotelName = it },
                    label = { Text("Hotel Name") },
                    leadingIcon = { Icon(Icons.Default.Hotel, null) },
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = hotelAddr, onValueChange = { hotelAddr = it },
                    label = { Text("Hotel Address") },
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = flightNo, onValueChange = { flightNo = it },
                    label = { Text("Flight No.") },
                    leadingIcon = { Icon(Icons.Default.Flight, null) },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("e.g. AI 131") }
                )
                OutlinedTextField(
                    value = trainNo, onValueChange = { trainNo = it },
                    label = { Text("Train No.") },
                    leadingIcon = { Icon(Icons.Default.Train, null) },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("e.g. 12627") }
                )
            }
            Spacer(Modifier.height(12.dp))

            // Status
            ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }) {
                OutlinedTextField(
                    value = status.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    label = { Text("Status") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                    statuses.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.replaceFirstChar { it.uppercase() }) },
                            onClick = { status = s; statusExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(Modifier.height(20.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        errorMsg = ""
                        if (title.isBlank()) { errorMsg = "Title required"; return@Button }
                        if (origin.isBlank()) { errorMsg = "Origin required"; return@Button }
                        if (destination.isBlank()) { errorMsg = "Destination required"; return@Button }
                        val t = TravelPlan(
                            id          = travel?.id ?: 0,
                            concertId   = concertId,
                            title       = title.trim(),
                            travelDate  = travelDate.trim().ifBlank { null },
                            travelTime  = travelTime.trim().ifBlank { null },
                            origin      = origin.trim(),
                            destination = destination.trim(),
                            travelMode  = mode,
                            distanceText = distText.trim().ifBlank { null },
                            durationText = durText.trim().ifBlank { null },
                            hotelName   = hotelName.trim().ifBlank { null },
                            hotelAddress = hotelAddr.trim().ifBlank { null },
                            flightNumber = flightNo.trim().ifBlank { null },
                            trainNumber  = trainNo.trim().ifBlank { null },
                            status      = status,
                            notes       = notes.trim().ifBlank { null }
                        )
                        onSave(t, if (isEdit) travel!!.id else null)
                    },
                    modifier = Modifier.weight(2f),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Plan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
