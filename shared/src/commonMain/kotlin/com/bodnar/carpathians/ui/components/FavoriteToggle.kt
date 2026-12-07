package com.bodnar.carpathians.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import com.bodnar.carpathians.theme.CarpathiansColors

@Composable
fun FavoriteToggle(
    isFavorite: Boolean,
    contentDescription: String,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fill = if (isFavorite) CarpathiansColors.Primary else CarpathiansColors.Glass
    val stroke = if (isFavorite) CarpathiansColors.Primary else CarpathiansColors.GlassBorder
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(fill.copy(alpha = if (isFavorite) 0.25f else 0.6f))
            .border(1.dp, stroke, CircleShape)
            .clickable { onToggle(!isFavorite) }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isFavorite) "★" else "☆",
            style = MaterialTheme.typography.titleMedium,
            color = if (isFavorite) CarpathiansColors.Primary else CarpathiansColors.TextNav,
        )
    }
}
