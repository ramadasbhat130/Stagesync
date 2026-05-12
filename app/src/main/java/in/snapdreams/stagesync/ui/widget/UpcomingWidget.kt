package `in`.snapdreams.stagesync.ui.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.glance.*
import androidx.glance.action.Action
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ToggleableStateKey
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import `in`.snapdreams.stagesync.MainActivity
import `in`.snapdreams.stagesync.data.api.RetrofitClient
import `in`.snapdreams.stagesync.data.model.Concert
import java.time.LocalDate

class UpcomingWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val concerts = try {
            val resp = RetrofitClient.api.getConcerts(perPage = 10, sort = "concert_date", dir = "ASC")
            if (resp.isSuccessful) resp.body()?.data?.filter { it.concertDate >= LocalDate.now().toString() } ?: emptyList()
            else emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        provideContent {
            GlanceTheme {
                WidgetContent(concerts)
            }
        }
    }

    @Composable
    private fun WidgetContent(concerts: List<Concert>) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF1A1045))
                .padding(12.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "StageSync",
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ColorProvider(Color.White))
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Image(
                    provider = ImageProvider(android.R.drawable.ic_menu_rotate),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier.size(20.dp).clickable(actionRunCallback<RefreshCallback>())
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Image(
                    provider = ImageProvider(android.R.drawable.ic_input_add),
                    contentDescription = "Add",
                    modifier = GlanceModifier.size(24.dp).clickable(actionStartActivity<MainActivity>())
                )
            }

            Spacer(modifier = GlanceModifier.height(12.dp))

            if (concerts.isEmpty()) {
                Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No upcoming shows", style = TextStyle(fontSize = 12.sp, color = ColorProvider(Color.LightGray)))
                }
            } else {
                concerts.take(4).forEach { concert ->
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(actionStartActivity<MainActivity>())
                    ) {
                        Text(
                            text = concert.artist,
                            style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = ColorProvider(Color.White))
                        )
                        Text(
                            text = "${formatDate(concert.concertDate)} · ${concert.city}",
                            style = TextStyle(fontSize = 11.sp, color = ColorProvider(Color.LightGray))
                        )
                    }
                }
            }
        }
    }

    private fun formatDate(date: String): String {
        return try {
            val parts = date.split("-")
            val months = listOf("","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
            "${parts[2]} ${months[parts[1].toInt()]}"
        } catch (_: Exception) { date }
    }
}

class RefreshCallback : androidx.glance.appwidget.action.ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: androidx.glance.action.ActionParameters) {
        UpcomingWidget().update(context, glanceId)
    }
}


class UpcomingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = UpcomingWidget()
}
