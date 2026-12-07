package com.bodnar.carpathians.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import carpathians.shared.generated.resources.Res
import carpathians.shared.generated.resources.favorite_remove
import carpathians.shared.generated.resources.favorites_count
import carpathians.shared.generated.resources.favorites_empty
import carpathians.shared.generated.resources.favorites_range_row
import carpathians.shared.generated.resources.favorites_sql_hint
import carpathians.shared.generated.resources.favorites_sql_title
import carpathians.shared.generated.resources.peak_height
import com.bodnar.carpathians.domain.favorites.FavoriteRangeStat
import com.bodnar.carpathians.domain.peaks.Peak
import com.bodnar.carpathians.theme.CarpathiansColors
import com.bodnar.carpathians.theme.CarpathiansShapes
import com.bodnar.carpathians.ui.components.FavoriteToggle
import com.bodnar.carpathians.ui.components.FitText
import org.jetbrains.compose.resources.stringResource

@Composable
fun FavoritesTab(
    viewModel: FavoritesViewModel,
    modifier: Modifier = Modifier,
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val report by viewModel.report.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(favorites) { viewModel.refreshReport() }

    Column(modifier.fillMaxSize()) {
        Text(
            text = stringResource(Res.string.favorites_count, favorites.size),
            style = MaterialTheme.typography.titleMedium,
            color = CarpathiansColors.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
        )

        if (favorites.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = stringResource(Res.string.favorites_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarpathiansColors.TextPleasant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(32.dp),
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 4.dp,
                bottom = 16.dp + WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (report.isNotEmpty()) {
                item { SqlReportCard(report) }
            }
            items(favorites.size, key = { favorites[it].id }) { index ->
                SavedPeakRow(
                    peak = favorites[index],
                    onRemove = { viewModel.toggle(favorites[index], false) },
                )
            }
        }
    }
}

@Composable
private fun SqlReportCard(report: List<FavoriteRangeStat>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CarpathiansShapes.Card)
            .background(CarpathiansColors.OverlayStrong)
            .border(1.dp, CarpathiansColors.GlassBorder, CarpathiansShapes.Card)
            .padding(14.dp),
    ) {
        Text(
            text = stringResource(Res.string.favorites_sql_title),
            style = MaterialTheme.typography.titleSmall,
            color = CarpathiansColors.White,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(Res.string.favorites_sql_hint),
            style = MaterialTheme.typography.bodySmall,
            color = CarpathiansColors.TextMuted,
        )
        Spacer(Modifier.height(8.dp))
        report.forEach { row ->
            Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("•  ", color = CarpathiansColors.Primary)
                Text(
                    text = stringResource(Res.string.favorites_range_row, row.range, row.count, row.maxHeight),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarpathiansColors.TextPleasant,
                )
            }
        }
    }
}

@Composable
private fun SavedPeakRow(
    peak: Peak,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CarpathiansShapes.Card)
            .background(CarpathiansColors.Glass)
            .border(1.dp, CarpathiansColors.GlassBorder, CarpathiansShapes.Card)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            FitText(
                text = peak.name,
                style = MaterialTheme.typography.titleMedium,
                color = CarpathiansColors.White,
                minFontSize = 12.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = peak.range + "  ·  " + stringResource(Res.string.peak_height, peak.heightMeters),
                style = MaterialTheme.typography.bodySmall,
                color = CarpathiansColors.TextMuted,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        FavoriteToggle(
            isFavorite = true,
            contentDescription = stringResource(Res.string.favorite_remove),
            onToggle = { onRemove() },
        )
    }
}
