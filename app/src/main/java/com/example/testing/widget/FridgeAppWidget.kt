package com.example.testing.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.testing.MainActivity
import com.example.testing.domain.model.Product
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class FridgeAppWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = FridgeWidgetPrefs.read(context)
        provideContent {
            FridgeWidgetContent(snapshot = snapshot)
        }
    }
}

@Composable
private fun FridgeWidgetContent(snapshot: FridgeWidgetSnapshot) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFFEAF4EF)))
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        horizontalAlignment = Alignment.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Холодильник",
            style = TextStyle(
                color = ColorProvider(Color(0xFF173B2A)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        if (snapshot.hasProduct) {
            Text(
                text = snapshot.productName.orEmpty(),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF0F241B)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = snapshot.expirationDate?.expirationText().orEmpty(),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF426858)),
                    fontSize = 12.sp
                )
            )
        } else {
            Text(
                text = "Продуктов нет",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF426858)),
                    fontSize = 14.sp
                )
            )
        }
    }
}

private fun Long.expirationText(): String {
    val zone = ZoneId.systemDefault()
    val today = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone).toLocalDate()
    val date = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days < 0 -> "Просрочено ${-days} дн. назад"
        days == 0L -> "Истекает сегодня"
        else -> "Осталось $days дн."
    }
}
