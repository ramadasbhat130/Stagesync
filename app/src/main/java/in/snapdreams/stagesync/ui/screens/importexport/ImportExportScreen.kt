package `in`.snapdreams.stagesync.ui.screens.importexport

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import `in`.snapdreams.stagesync.ui.components.formatDate
import `in`.snapdreams.stagesync.ui.components.formatMoney
import `in`.snapdreams.stagesync.ui.theme.*
import `in`.snapdreams.stagesync.viewmodel.ConcertViewModel
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ImportExportScreen(vm: ConcertViewModel) {
    val context     = LocalContext.current
    val state       by vm.state.collectAsState()
    val scope       = rememberCoroutineScope()
    var importMsg   by remember { mutableStateOf("") }
    var importOk    by remember { mutableStateOf(true) }
    var exporting   by remember { mutableStateOf(false) }
    var previewRows by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var previewName by remember { mutableStateOf("") }
    var importing   by remember { mutableStateOf(false) }

    // File picker launcher
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val stream = context.contentResolver.openInputStream(uri) ?: return@rememberLauncherForActivityResult
            val text   = stream.bufferedReader().readText()
            stream.close()
            val fileName = uri.lastPathSegment ?: "file"
            previewName = fileName

            // Parse CSV or JSON
            val rows = when {
                fileName.endsWith(".json", ignoreCase = true) -> {
                    val type = object : com.google.gson.reflect.TypeToken<List<Map<String, String>>>() {}.type
                    com.google.gson.Gson().fromJson<List<Map<String, String>>>(text, type)
                }
                else -> { // CSV
                    val lines = text.replace("\r", "").split("\n").filter { it.isNotBlank() }
                    if (lines.size < 2) { importMsg = "CSV needs header + at least one data row"; importOk = false; return@rememberLauncherForActivityResult }
                    val headers = lines[0].split(",").map { it.trim().trim('"').lowercase() }
                    lines.drop(1).map { line ->
                        val vals = line.split(",").map { it.trim().trim('"') }
                        headers.zip(vals).toMap()
                    }
                }
            }
            previewRows = rows.filter { it.values.any { v -> v.isNotBlank() } }
            importMsg = "Found ${previewRows.size} rows in $fileName"
            importOk  = true
        } catch (e: Exception) {
            importMsg = "Failed to read file: ${e.message}"
            importOk  = false
        }
    }

    fun exportCSV() {
        exporting = true
        scope.launch {
            try {
                val concerts = state.concerts
                val cols = listOf("artist","organizer_name","concert_date","concert_time",
                    "city","venue","concert_type","amount_agreed","amount_paid","payment_status","notes")
                val header = cols.joinToString(",")
                val rows = concerts.map { c ->
                    listOf(c.artist, c.organizerName ?: "", c.concertDate, c.concertTime ?: "",
                        c.city, c.venue ?: "", c.concertType,
                        c.amountAgreed.toString(), c.amountPaid.toString(),
                        c.paymentStatus, c.notes ?: "")
                        .map { "\"${it.replace("\"","\"\"")}\"" }
                        .joinToString(",")
                }
                val csv = (listOf(header) + rows).joinToString("\n")

                val file = File(context.cacheDir, "stagesync_export.csv")
                file.writeText(csv)
                val uri = FileProvider.getUriForFile(context,
                    "${context.packageName}.provider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Export CSV"))
            } catch (e: Exception) {
                importMsg = "Export failed: ${e.message}"; importOk = false
            }
            exporting = false
        }
    }

    fun exportJSON() {
        exporting = true
        scope.launch {
            try {
                val json = com.google.gson.GsonBuilder().setPrettyPrinting()
                    .create().toJson(state.concerts)
                val file = File(context.cacheDir, "stagesync_export.json")
                file.writeText(json)
                val uri = FileProvider.getUriForFile(context,
                    "${context.packageName}.provider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Export JSON"))
            } catch (e: Exception) {
                importMsg = "Export failed: ${e.message}"; importOk = false
            }
            exporting = false
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Export card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldLight,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Upload, null, tint = GoldDark,
                                    modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Export Concerts", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Text("${state.totalCount} concerts ready to export",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Download all your concerts as CSV (opens in Excel/Sheets) or JSON for reimporting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportCSV() },
                            modifier = Modifier.weight(1f),
                            enabled = !exporting,
                            colors = ButtonDefaults.buttonColors(containerColor = Gold)
                        ) {
                            Icon(Icons.Default.GridOn, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { exportJSON() },
                            modifier = Modifier.weight(1f),
                            enabled = !exporting
                        ) {
                            Icon(Icons.Default.Code, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("JSON", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Import card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SapphireLight,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Download, null, tint = Sapphire,
                                    modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Import Concerts", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                            Text("CSV or JSON file",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Required columns: artist, concert_date, city\n" +
                        "Optional: organizer_name, venue, concert_time, amount_agreed, amount_paid, payment_status, notes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    // Pick file button
                    OutlinedButton(
                        onClick = { filePicker.launch("*/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FolderOpen, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Choose .csv or .json file")
                    }

                    // Result message
                    if (importMsg.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (importOk) EmeraldLight else RubyLight
                        ) {
                            Text(
                                importMsg,
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                color = if (importOk) Emerald else Ruby,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Preview + import button
                    if (previewRows.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text("Preview (first 3 rows):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        previewRows.take(3).forEachIndexed { i, row ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Row ${i + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gold, fontWeight = FontWeight.Bold)
                                    Text(
                                        row.entries.take(5)
                                            .joinToString(" · ") { "${it.key}: ${it.value}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                importing = true
                                // The API expects rows as list of map<string,string>
                                // ConcertViewModel doesn't have import directly — call API
                                // We'll use a coroutine with the API directly
                                scope.launch {
                                    try {
                                        val resp = `in`.snapdreams.stagesync.data.api.RetrofitClient.api
                                            .importConcerts(
                                                `in`.snapdreams.stagesync.data.model.ImportRequest(previewRows)
                                            )
                                        if (resp.isSuccessful && resp.body() != null) {
                                            val b = resp.body()!!
                                            importMsg = "✓ Imported ${b.imported} of ${b.total} concerts" +
                                                    if (b.errors.isNotEmpty()) " · ${b.errors.size} errors" else ""
                                            importOk = b.errors.isEmpty()
                                            previewRows = emptyList()
                                            vm.refresh()
                                        } else {
                                            importMsg = "Import failed"
                                            importOk  = false
                                        }
                                    } catch (e: Exception) {
                                        importMsg = "Network error: ${e.message}"
                                        importOk  = false
                                    }
                                    importing = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !importing,
                            colors = ButtonDefaults.buttonColors(containerColor = Sapphire)
                        ) {
                            if (importing) {
                                CircularProgressIndicator(Modifier.size(18.dp),
                                    color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Upload, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Import ${previewRows.size} Concerts",
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Format reference
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("CSV Format Reference",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            "artist, concert_date, city, concert_time,\n" +
                            "venue, venue_address, organizer_name,\n" +
                            "concert_type, amount_agreed, amount_paid,\n" +
                            "payment_status, notes",
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• Date format: YYYY-MM-DD\n" +
                        "• payment_status: pending / partial / paid / overdue\n" +
                        "• concert_type: Live Concert / Private Event / Corporate Show / Festival / Virtual",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}
