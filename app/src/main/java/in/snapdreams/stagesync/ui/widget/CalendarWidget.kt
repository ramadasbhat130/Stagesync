package `in`.snapdreams.stagesync.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import `in`.snapdreams.stagesync.MainActivity
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.Concert
import java.time.LocalDate
import java.time.YearMonth

class CalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val concerts = try {
            val r = RetrofitClient.api.getCalendar(today.year, today.monthValue)
            if (r.isSuccessful) r.body() ?: emptyList() else emptyList()
        } catch (_: Exception) { emptyList() }

        provideContent {
            GlanceTheme {
                CalendarContent(today, concerts)
            }
        }
    }

    @Composable
    private fun CalendarContent(today: LocalDate, concerts: List<Concert>) {
        val ym = YearMonth.of(today.year, today.monthValue)
        val daysInMonth = ym.lengthOfMonth()
        val firstDay = ym.atDay(1).dayOfWeek.value % 7
        val concertDates = concerts.map { it.concertDate }.toSet()

        Column(
            modifier = GlanceModifier.fillMaxSize()
                .background(Color(0xFF1A1045))
                .padding(8.dp)
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${today.month.name.take(3)} ${today.year}",
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ColorProvider(Color.White)),
                    modifier = GlanceModifier.defaultWeight()
                )
                Image(
                    provider = ImageProvider(android.R.drawable.ic_menu_rotate),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier.size(16.dp).clickable(actionRunCallback<CalendarRefreshCallback>())
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            // DOW Headers
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                listOf("S","M","T","W","T","F","S").forEach {
                    Text(it, modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(fontSize = 10.sp, color = ColorProvider(Color.LightGray), textAlign = TextAlign.Center))
                }
            }

            val totalCells = firstDay + daysInMonth
            val rows = (totalCells + 6) / 7
            for (row in 0 until rows) {
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    for (col in 0..6) {
                        val cellIndex = row * 7 + col
                        val day = cellIndex - firstDay + 1
                        if (day in 1..daysInMonth) {
                            val dateStr = "${today.year}-${today.monthValue.toString().padStart(2,'0')}-${day.toString().padStart(2,'0')}"
                            val hasEvent = concertDates.contains(dateStr)
                            val isToday = day == today.dayOfMonth

                            Box(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight().clickable(actionStartActivity<MainActivity>()),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        color = if (isToday) ColorProvider(Color(0xFFC9973A)) else ColorProvider(Color.White),
                                        fontWeight = if (isToday || hasEvent) FontWeight.Bold else FontWeight.Normal,
                                        textDecoration = if (hasEvent) TextDecoration.Underline else TextDecoration.None
                                    )
                                )
                            }
                        } else {
                            Spacer(modifier = GlanceModifier.defaultWeight())
                        }
                    }
                }
            }
        }
    }
}

class CalendarRefreshCallback : androidx.glance.appwidget.action.ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: androidx.glance.action.ActionParameters) {
        CalendarWidget().update(context, glanceId)
    }
}

class CalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarWidget()
}
