package com.vibe.halo.mobile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import com.vibe.halo.mobile.notifications.CompanionNotifications
import com.vibe.halo.mobile.notifications.NotificationRetention
import kotlin.math.roundToInt

@Composable fun NotificationRetentionCard() {
    val context = LocalContext.current
    var minutes by remember { mutableIntStateOf(NotificationRetention.minutes(context)) }
    HaloCard {
        Row(Modifier.fillMaxWidth()) {
            Text(tr("通知自动清理"), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text("$minutes " + tr("分钟"), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        }
        Slider(value = minutes.toFloat(), onValueChange = { minutes = it.roundToInt() },
            onValueChangeFinished = { CompanionNotifications.setRetentionMinutes(context, minutes) },
            colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
            valueRange = NotificationRetention.MIN_MINUTES.toFloat()..NotificationRetention.MAX_MINUTES.toFloat(),
            steps = NotificationRetention.MAX_MINUTES - NotificationRetention.MIN_MINUTES - 1,
            modifier = Modifier.fillMaxWidth().testTag("notification-retention"))
        Text(tr("只清理通知栏；应用内消息和待处理请求仍会保留。"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
