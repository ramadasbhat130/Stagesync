package `in`.snapdreams.stagesync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.snapdreams.stagesync.data.model.Concert
import `in`.snapdreams.stagesync.ui.theme.*

// ── UPCOMING CONCERT CARD ──────────────────────────────────────────────────────

@Composable
fun UpcomingConcertCard(c: Concert, onClick: () -> Unit) {
    val days = daysUntil(c.concertDate)
    val tagColor = when {
        days == 0  -> Emerald
        days <= 7  -> Amber
        else       -> Sapphire
    }
    val tagText = when {
        days == 0  -> "TODAY"
        days == 1  -> "TOMORROW"
        else       -> "${days}d away"
    }
    Card(
        modifier  = Modifier.width(220.dp).clickable(onClick = onClick),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(shape = RoundedCornerShape(50), color = tagColor.copy(alpha = 0.15f)) {
                Text(tagText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall, color = tagColor, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(8.dp))
            Text(c.artist, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
            Text(c.venue ?: c.city, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(formatDate(c.concertDate) + if (c.concertTime != null) " · ${formatTime(c.concertTime)}" else "",
                style = MaterialTheme.typography.labelMedium, color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Agreed", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                    Text(formatMoney(c.amountAgreed), style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Balance", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                    Text(if (c.balance > 0) formatMoney(c.balance) else "—",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        color = if (c.balance > 0) Ruby else Emerald)
                }
            }
        }
    }
}

// ── STAT CARD ──────────────────────────────────────────────────────────────────

@Composable
fun StatCard(
    label: String,
    value: String,
    note: String = "",
    icon: ImageVector,
    accentColor: Color = Gold,
    containerColor: Color = GoldLight,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp)
            Text(value, style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            if (note.isNotEmpty())
                Text(note, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ── PAYMENT BADGE ──────────────────────────────────────────────────────────────

@Composable
fun PaymentBadge(status: String) {
    val (bg, fg, text) = when (status) {
        "paid"    -> Triple(EmeraldLight, Emerald, "Paid")
        "partial" -> Triple(TealLight, Teal, "Partial")
        "overdue" -> Triple(RubyLight, Ruby, "Overdue")
        else      -> Triple(AmberLight, Amber, "Pending")
    }
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
    }
}

// ── PROGRESS BAR ───────────────────────────────────────────────────────────────

@Composable
fun PaymentProgress(percent: Int, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
            color = Gold,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text("$percent%", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Monospace)
    }
}

// ── AVATAR ─────────────────────────────────────────────────────────────────────

@Composable
fun InitialsAvatar(name: String, size: Int = 40) {
    val initials = name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2).joinToString("")
    val colors = listOf(Gold, Sapphire, Emerald, Violet, Teal, Ruby, Amber)
    val color  = colors[(name.firstOrNull()?.code ?: 0) % colors.size]
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.7f)))),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = Color.White, fontWeight = FontWeight.ExtraBold,
            fontSize = (size * 0.35).sp)
    }
}

// ── SECTION HEADER ─────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, count: Int? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.5.sp)
        if (count != null)
            Surface(shape = RoundedCornerShape(50), color = Gold) {
                Text("$count", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall, color = Color.White,
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
    }
}

// ── EMPTY STATE ────────────────────────────────────────────────────────────────

@Composable
fun EmptyState(icon: ImageVector, message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── MONEY FORMAT ───────────────────────────────────────────────────────────────

fun formatMoney(amount: Double): String {
    return when {
        amount >= 10_000_000 -> "₹%.1fCr".format(amount / 10_000_000)
        amount >= 100_000    -> "₹%.1fL".format(amount / 100_000)
        else                 -> "₹%,.0f".format(amount)
    }
}

fun formatDate(date: String): String {
    if (date.isEmpty()) return "—"
    return try {
        val parts = date.split("-")
        val months = listOf("","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
        "${parts[2].toInt()} ${months[parts[1].toInt()]} ${parts[0]}"
    } catch (e: Exception) { date }
}

fun formatTime(time: String?): String {
    if (time.isNullOrEmpty()) return ""
    return try {
        val parts = time.split(":")
        val h = parts[0].toInt()
        val m = parts[1]
        val ampm = if (h >= 12) "PM" else "AM"
        val h12 = if (h % 12 == 0) 12 else h % 12
        "$h12:$m $ampm"
    } catch (e: Exception) { time }
}

fun daysUntil(date: String): Int {
    return try {
        val today = java.time.LocalDate.now()
        val target = java.time.LocalDate.parse(date)
        java.time.temporal.ChronoUnit.DAYS.between(today, target).toInt()
    } catch (e: Exception) { -1 }
}
