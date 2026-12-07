package com.bodnar.carpathians.ui.peaks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import carpathians.shared.generated.resources.Res
import carpathians.shared.generated.resources.back
import carpathians.shared.generated.resources.difficulty_easy
import carpathians.shared.generated.resources.difficulty_hard
import carpathians.shared.generated.resources.difficulty_medium
import carpathians.shared.generated.resources.favorite_add
import carpathians.shared.generated.resources.favorite_remove
import carpathians.shared.generated.resources.ic_arrow_forward
import carpathians.shared.generated.resources.peak_about
import carpathians.shared.generated.resources.peak_ascent
import carpathians.shared.generated.resources.peak_height
import carpathians.shared.generated.resources.peak_highlights
import carpathians.shared.generated.resources.peak_length
import carpathians.shared.generated.resources.peak_nearby
import carpathians.shared.generated.resources.peak_season
import carpathians.shared.generated.resources.peak_select_prompt
import carpathians.shared.generated.resources.peaks_empty
import carpathians.shared.generated.resources.peaks_refresh
import carpathians.shared.generated.resources.peaks_retry
import carpathians.shared.generated.resources.peaks_title
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.peaks.Peak
import com.bodnar.carpathians.theme.CarpathiansColors
import com.bodnar.carpathians.theme.CarpathiansShapes
import com.bodnar.carpathians.ui.adaptive.ScreenLayout
import com.bodnar.carpathians.ui.components.FavoriteToggle
import com.bodnar.carpathians.ui.components.FitText
import com.bodnar.carpathians.ui.components.GlassChip
import com.bodnar.carpathians.ui.components.message
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private fun difficultyColor(difficulty: String): Color = when (difficulty.lowercase()) {
    "easy" -> CarpathiansColors.Primary
    "medium" -> CarpathiansColors.Warning
    "hard" -> CarpathiansColors.Danger
    else -> CarpathiansColors.Info
}

private fun difficultyRes(difficulty: String): StringResource = when (difficulty.lowercase()) {
    "easy" -> Res.string.difficulty_easy
    "medium" -> Res.string.difficulty_medium
    "hard" -> Res.string.difficulty_hard
    else -> Res.string.difficulty_medium
}

private fun Double.trimmed(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString()

@Composable
fun PeaksListDetail(
    viewModel: PeaksViewModel,
    layout: ScreenLayout,
    favoriteIds: Set<Int>,
    onToggleFavorite: (Peak, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = viewModel.peaks.collectAsLazyPagingItems()
    val selected by viewModel.selected.collectAsStateWithLifecycle()

    if (layout == ScreenLayout.Expanded) {
        Row(modifier.fillMaxSize()) {
            PeaksList(
                items = items,
                selectedId = selected?.id,
                onSelect = { viewModel.select(it) },
                favoriteIds = favoriteIds,
                onToggleFavorite = onToggleFavorite,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(CarpathiansColors.GlassBorder))
            PeakDetailPane(
                peak = selected,
                onBack = null,
                isFavorite = selected?.id in favoriteIds,
                onToggleFavorite = onToggleFavorite,
                modifier = Modifier.weight(1.3f).fillMaxHeight(),
            )
        }
    } else {
        val current = selected
        if (current != null) {
            PeakDetailPane(
                peak = current,
                onBack = { viewModel.select(null) },
                isFavorite = current.id in favoriteIds,
                onToggleFavorite = onToggleFavorite,
                modifier = modifier.fillMaxSize(),
            )
        } else {
            PeaksList(
                items = items,
                selectedId = null,
                onSelect = { viewModel.select(it) },
                favoriteIds = favoriteIds,
                onToggleFavorite = onToggleFavorite,
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun PeaksList(
    items: LazyPagingItems<Peak>,
    selectedId: Int?,
    onSelect: (Peak) -> Unit,
    favoriteIds: Set<Int>,
    onToggleFavorite: (Peak, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FitText(
                text = stringResource(Res.string.peaks_title),
                style = MaterialTheme.typography.titleLarge,
                color = CarpathiansColors.White,
                minFontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { items.refresh() }) {
                Text(
                    text = stringResource(Res.string.peaks_refresh),
                    style = MaterialTheme.typography.labelLarge,
                    color = CarpathiansColors.Primary,
                    maxLines = 1,
                )
            }
        }

        val refresh = items.loadState.refresh
        when {
            refresh is LoadState.Loading && items.itemCount == 0 ->
                CenterBox { CircularProgressIndicator(color = CarpathiansColors.Primary) }

            refresh is LoadState.Error && items.itemCount == 0 ->
                CenterBox { LoadError(refresh.error, onRetry = { items.retry() }) }

            refresh is LoadState.NotLoading && items.itemCount == 0 ->
                CenterBox {
                    Text(
                        stringResource(Res.string.peaks_empty),
                        color = CarpathiansColors.TextPleasant,
                    )
                }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = 16.dp + WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    count = items.itemCount,
                    key = items.itemKey { it.id },
                ) { index ->
                    items[index]?.let { peak ->
                        PeakListItem(
                            peak = peak,
                            isSelected = peak.id == selectedId,
                            isFavorite = peak.id in favoriteIds,
                            onToggleFavorite = { make -> onToggleFavorite(peak, make) },
                            onClick = { onSelect(peak) },
                        )
                    }
                }

                when (val append = items.loadState.append) {
                    is LoadState.Loading -> item {
                        CenterBox(Modifier.padding(16.dp)) {
                            CircularProgressIndicator(
                                color = CarpathiansColors.Primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    is LoadState.Error -> item {
                        CenterBox(Modifier.padding(16.dp)) {
                            LoadError(append.error, onRetry = { items.retry() })
                        }
                    }

                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun PeakListItem(
    peak: Peak,
    isSelected: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val border = if (isSelected) CarpathiansColors.Primary else CarpathiansColors.GlassBorder
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CarpathiansShapes.Card)
            .background(if (isSelected) CarpathiansColors.GlassHover else CarpathiansColors.Glass)
            .border(1.dp, border, CarpathiansShapes.Card)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CarpathiansShapes.Chip)
                .background(difficultyColor(peak.difficulty).copy(alpha = 0.25f))
                .border(1.dp, difficultyColor(peak.difficulty), CarpathiansShapes.Chip),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = peak.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = CarpathiansColors.White,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FitText(
                text = peak.name,
                style = MaterialTheme.typography.titleMedium,
                color = CarpathiansColors.White,
                minFontSize = 12.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${peak.range} · ${stringResource(difficultyRes(peak.difficulty))}",
                style = MaterialTheme.typography.bodySmall,
                color = CarpathiansColors.TextMuted,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(Res.string.peak_height, peak.heightMeters) +
                    "  ·  " + stringResource(Res.string.peak_length, peak.routeLengthKm.trimmed()),
                style = MaterialTheme.typography.bodySmall,
                color = CarpathiansColors.TextPleasant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        FavoriteToggle(
            isFavorite = isFavorite,
            contentDescription = stringResource(
                if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add,
            ),
            onToggle = onToggleFavorite,
        )
    }
}

@Composable
private fun PeakDetailPane(
    peak: Peak?,
    onBack: (() -> Unit)?,
    isFavorite: Boolean,
    onToggleFavorite: (Peak, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (peak == null) {
        CenterBox(modifier) {
            Text(
                text = stringResource(Res.string.peak_select_prompt),
                style = MaterialTheme.typography.titleMedium,
                color = CarpathiansColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(32.dp),
            )
        }
        return
    }

    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(
                bottom = 16.dp + WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding(),
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(difficultyColor(peak.difficulty).copy(alpha = 0.22f)),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (onBack != null) {
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) {
                    Icon(
                        painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ic_arrow_forward),
                        contentDescription = stringResource(Res.string.back),
                        tint = CarpathiansColors.White,
                        modifier = Modifier.size(20.dp).rotate(180f),
                    )
                }
            }
            FavoriteToggle(
                isFavorite = isFavorite,
                contentDescription = stringResource(
                    if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add,
                ),
                onToggle = { make -> onToggleFavorite(peak, make) },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                FitText(
                    text = peak.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CarpathiansColors.White,
                    minFontSize = 18.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = peak.range,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarpathiansColors.TextPleasant,
                    maxLines = 1,
                )
            }
        }

        Column(Modifier.padding(16.dp)) {
            FlowStats(peak)
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.peak_season, peak.bestSeason),
                style = MaterialTheme.typography.bodyMedium,
                color = CarpathiansColors.TextMuted,
            )
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(Res.string.peak_about))
            Spacer(Modifier.height(8.dp))
            Text(
                text = peak.description,
                style = MaterialTheme.typography.bodyMedium,
                color = CarpathiansColors.TextPleasant,
            )
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(Res.string.peak_highlights))
            Spacer(Modifier.height(8.dp))
            peak.highlights.forEach { highlight ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•  ", color = CarpathiansColors.Primary)
                    Text(highlight, style = MaterialTheme.typography.bodyMedium, color = CarpathiansColors.TextPleasant)
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(Res.string.peak_nearby))
            Spacer(Modifier.height(8.dp))
            peak.nearbyTrails.forEach { trail ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•  ", color = CarpathiansColors.Primary)
                    Text(trail, style = MaterialTheme.typography.bodyMedium, color = CarpathiansColors.TextPleasant)
                }
            }
        }
    }
}

@Composable
private fun FlowStats(peak: Peak) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassChip(text = stringResource(Res.string.peak_height, peak.heightMeters), dotColor = difficultyColor(peak.difficulty))
        GlassChip(text = stringResource(Res.string.peak_length, peak.routeLengthKm.trimmed()))
        GlassChip(text = stringResource(Res.string.peak_ascent, peak.ascentHours.trimmed()))
        GlassChip(text = stringResource(difficultyRes(peak.difficulty)))
        GlassChip(text = peak.range)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = CarpathiansColors.White,
    )
}

@Composable
private fun LoadError(error: Throwable, onRetry: () -> Unit) {
    val authError = (error as? PeaksLoadException)?.error ?: AuthError.Unknown
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(authError.message),
            style = MaterialTheme.typography.bodyMedium,
            color = CarpathiansColors.TextPleasant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onRetry) {
            Text(
                text = stringResource(Res.string.peaks_retry),
                style = MaterialTheme.typography.labelLarge,
                color = CarpathiansColors.Primary,
            )
        }
    }
}

@Composable
private fun CenterBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { content() }
}
