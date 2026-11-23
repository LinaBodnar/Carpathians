package com.bodnar.carpathians.ui.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import carpathians.shared.generated.resources.ic_arrow_forward
import carpathians.shared.generated.resources.recipe_calories
import carpathians.shared.generated.resources.recipe_ingredients
import carpathians.shared.generated.resources.recipe_instructions
import carpathians.shared.generated.resources.recipe_rating
import carpathians.shared.generated.resources.recipe_select_prompt
import carpathians.shared.generated.resources.recipe_servings
import carpathians.shared.generated.resources.recipe_time_min
import carpathians.shared.generated.resources.recipes_empty
import carpathians.shared.generated.resources.recipes_refresh
import carpathians.shared.generated.resources.recipes_retry
import carpathians.shared.generated.resources.recipes_title
import com.bodnar.carpathians.domain.recipes.Recipe
import com.bodnar.carpathians.theme.CarpathiansColors
import com.bodnar.carpathians.theme.CarpathiansShapes
import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.ui.adaptive.ScreenLayout
import com.bodnar.carpathians.ui.components.FitText
import com.bodnar.carpathians.ui.components.GlassChip
import com.bodnar.carpathians.ui.components.message
import org.jetbrains.compose.resources.stringResource

private fun difficultyColor(difficulty: String): Color = when (difficulty.lowercase()) {
    "easy" -> CarpathiansColors.Primary
    "medium" -> CarpathiansColors.Warning
    "hard" -> CarpathiansColors.Danger
    else -> CarpathiansColors.Info
}

@Composable
fun RecipesListDetail(
    viewModel: RecipesViewModel,
    layout: ScreenLayout,
    modifier: Modifier = Modifier,
) {
    val items = viewModel.recipes.collectAsLazyPagingItems()
    val selected by viewModel.selected.collectAsStateWithLifecycle()

    if (layout == ScreenLayout.Expanded) {
        Row(modifier.fillMaxSize()) {
            RecipesList(
                items = items,
                selectedId = selected?.id,
                onSelect = { viewModel.select(it) },
                showArrow = false,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(CarpathiansColors.GlassBorder))
            RecipeDetailPane(
                recipe = selected,
                onBack = null,
                modifier = Modifier.weight(1.3f).fillMaxHeight(),
            )
        }
    } else {
        val current = selected
        if (current != null) {
            RecipeDetailPane(
                recipe = current,
                onBack = { viewModel.select(null) },
                modifier = modifier.fillMaxSize(),
            )
        } else {
            RecipesList(
                items = items,
                selectedId = null,
                onSelect = { viewModel.select(it) },
                showArrow = true,
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun RecipesList(
    items: LazyPagingItems<Recipe>,
    selectedId: Int?,
    onSelect: (Recipe) -> Unit,
    showArrow: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FitText(
                text = stringResource(Res.string.recipes_title),
                style = MaterialTheme.typography.titleLarge,
                color = CarpathiansColors.White,
                minFontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { items.refresh() }) {
                Text(
                    text = stringResource(Res.string.recipes_refresh),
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
                        stringResource(Res.string.recipes_empty),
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
                    items[index]?.let { recipe ->
                        RecipeListItem(
                            recipe = recipe,
                            isSelected = recipe.id == selectedId,
                            showArrow = showArrow,
                            onClick = { onSelect(recipe) },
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
private fun RecipeListItem(
    recipe: Recipe,
    isSelected: Boolean,
    showArrow: Boolean,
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
                .background(difficultyColor(recipe.difficulty).copy(alpha = 0.25f))
                .border(1.dp, difficultyColor(recipe.difficulty), CarpathiansShapes.Chip),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = recipe.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = CarpathiansColors.White,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FitText(
                text = recipe.name,
                style = MaterialTheme.typography.titleMedium,
                color = CarpathiansColors.White,
                minFontSize = 12.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${recipe.cuisine} · ${recipe.difficulty}",
                style = MaterialTheme.typography.bodySmall,
                color = CarpathiansColors.TextMuted,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(Res.string.recipe_time_min, recipe.totalTimeMinutes) +
                    "  ·  ★ ${recipe.rating}",
                style = MaterialTheme.typography.bodySmall,
                color = CarpathiansColors.TextPleasant,
                maxLines = 1,
            )
        }
        if (showArrow) {
            Icon(
                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = CarpathiansColors.TextNav,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun RecipeDetailPane(
    recipe: Recipe?,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (recipe == null) {
        CenterBox(modifier) {
            Text(
                text = stringResource(Res.string.recipe_select_prompt),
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
                .background(difficultyColor(recipe.difficulty).copy(alpha = 0.22f)),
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
            FitText(
                text = recipe.name,
                style = MaterialTheme.typography.headlineMedium,
                color = CarpathiansColors.White,
                minFontSize = 18.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            )
        }

        Column(Modifier.padding(16.dp)) {
            FlowStats(recipe)
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(Res.string.recipe_ingredients))
            Spacer(Modifier.height(8.dp))
            recipe.ingredients.forEach { ingredient ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•  ", color = CarpathiansColors.Primary)
                    Text(ingredient, style = MaterialTheme.typography.bodyMedium, color = CarpathiansColors.TextPleasant)
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(Res.string.recipe_instructions))
            Spacer(Modifier.height(8.dp))
            recipe.instructions.forEachIndexed { index, step ->
                Row(Modifier.padding(vertical = 4.dp)) {
                    Text(
                        "${index + 1}.  ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CarpathiansColors.Primary,
                    )
                    Text(step, style = MaterialTheme.typography.bodyMedium, color = CarpathiansColors.TextPleasant)
                }
            }
        }
    }
}

@Composable
private fun FlowStats(recipe: Recipe) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassChip(text = stringResource(Res.string.recipe_time_min, recipe.totalTimeMinutes), dotColor = difficultyColor(recipe.difficulty))
        GlassChip(text = stringResource(Res.string.recipe_servings, recipe.servings))
        GlassChip(text = stringResource(Res.string.recipe_calories, recipe.caloriesPerServing))
        GlassChip(text = stringResource(Res.string.recipe_rating, recipe.rating.toString(), recipe.reviewCount))
        GlassChip(text = recipe.cuisine)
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
    val authError = (error as? RecipesLoadException)?.error ?: AuthError.Unknown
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
                text = stringResource(Res.string.recipes_retry),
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
