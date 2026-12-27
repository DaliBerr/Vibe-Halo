package com.vibe.halo.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class Glyph(path: String) {
    Inbox("M3 13L6 5H18L21 13V19H3Z M3 13H8L10 16H14L16 13H21"),
    History("M3 5V10H8 M3.4 10A9 9 0 1 1 5 18 M12 7V12L15 14"),
    Computer("M4 4H20Q22 4 22 6V15Q22 17 20 17H4Q2 17 2 15V6Q2 4 4 4Z M12 17V21 M8 21H16"),
    Phone("M8 2H16Q18 2 18 4V20Q18 22 16 22H8Q6 22 6 20V4Q6 2 8 2Z M11 18H13"),
    Add("M5 12H19 M12 5V19"),
    Refresh("M21 5V10H16 M3 19V14H8 M4 9A8.5 8.5 0 0 1 20.5 10 M20 15A8.5 8.5 0 0 1 3.5 14"),
    Back("M20 12H4 M11 5L4 12L11 19"),
    Next("M9 6L15 12L9 18"),
    Down("M6 9L12 15L18 9"),
    Up("M6 15L12 9L18 15"),
    Edit("M4 16L16 4Q17.5 2.5 19 4L20 5Q21.5 6.5 20 8L8 20L3 21Z M14 6L18 10"),
    Bell("M5 11Q5 4 12 4Q19 4 19 11V13L21 17H3L5 13Z M12 2V4 M10 20Q12 23 14 20"),
    Muted("M3 3L21 21 M10 20Q12 23 14 20 M6 7Q5 9 5 11V13L3 17H17 M10 4Q19 3 19 11V13 M12 2V4"),
    Settings("M10 2H14L15 5L17 6L20 5L22 9L19.5 11V13L22 15L20 19L17 18L15 19L14 22H10L9 19L7 18L4 19L2 15L4.5 13V11L2 9L4 5L7 6L9 5Z M15.5 12A3.5 3.5 0 1 1 8.5 12A3.5 3.5 0 1 1 15.5 12"),
    Globe("M21.5 12A9.5 9.5 0 1 1 2.5 12A9.5 9.5 0 1 1 21.5 12 M2.5 12H21.5 M12 2.5C6 8 6 16 12 21.5C18 16 18 8 12 2.5"),
    Check("M4 12L9 17L20 6");

    val image by lazy {
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(PathParser().parsePathString(path).toNodes(), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }.build()
    }
}

@Composable internal fun ActionIcon(glyph: Glyph, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) { Icon(glyph.image, tr(label)) }
}

@Composable internal fun PageTitle(title: String, back: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) ActionIcon(Glyph.Back, "返回", onClick = back)
        Text(tr(title), Modifier.weight(1f), fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
        actions()
    }
}

@Composable internal fun EmptyListHint(glyph: Glyph, title: String, action: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(top = 72.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(88.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            Icon(glyph.image, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(tr(title), color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) Button(onClick = action) { Text(tr("连接电脑")) }
    }
}
