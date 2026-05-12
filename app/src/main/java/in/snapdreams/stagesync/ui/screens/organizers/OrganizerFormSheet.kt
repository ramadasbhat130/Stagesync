package `in`.snapdreams.stagesync.ui.screens.organizers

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
import `in`.snapdreams.stagesync.data.model.Organizer
import `in`.snapdreams.stagesync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizerFormSheet(
    organizer: Organizer?,
    onSave: (Organizer, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val isEdit = organizer != null && organizer.id > 0

    var name    by remember { mutableStateOf(organizer?.name ?: "") }
    var contact by remember { mutableStateOf(organizer?.contact ?: "") }
    var phone   by remember { mutableStateOf(organizer?.phone ?: "") }
    var email   by remember { mutableStateOf(organizer?.email ?: "") }
    var city    by remember { mutableStateOf(organizer?.city ?: "") }
    var notes   by remember { mutableStateOf(organizer?.notes ?: "") }
    var errorMsg by remember { mutableStateOf("") }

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
                    if (isEdit) "Edit Organizer" else "Add Organizer",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close")
                }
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

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Name *") },
                leadingIcon = { Icon(Icons.Default.Business, null, tint = Gold) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = contact, onValueChange = { contact = it },
                label = { Text("Contact Person") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Phone") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = city, onValueChange = { city = it },
                label = { Text("City") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Gold) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancel") }

                Button(
                    onClick = {
                        errorMsg = ""
                        if (name.isBlank()) { errorMsg = "Name required"; return@Button }
                        val org = Organizer(
                            id      = organizer?.id ?: 0,
                            name    = name.trim(),
                            contact = contact.trim().ifBlank { null },
                            phone   = phone.trim().ifBlank { null },
                            email   = email.trim().ifBlank { null },
                            city    = city.trim().ifBlank { null },
                            notes   = notes.trim().ifBlank { null }
                        )
                        onSave(org, if (isEdit) organizer!!.id else null)
                    },
                    modifier = Modifier.weight(2f),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Organizer", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
