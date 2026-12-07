package com.bodnar.carpathians.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import carpathians.shared.generated.resources.Res
import carpathians.shared.generated.resources.home_greeting
import carpathians.shared.generated.resources.home_logout
import carpathians.shared.generated.resources.home_replay_onboarding
import carpathians.shared.generated.resources.home_routes
import carpathians.shared.generated.resources.tab_peaks
import carpathians.shared.generated.resources.tab_saved
import com.bodnar.carpathians.core.mvi.CollectEffects
import com.bodnar.carpathians.theme.CarpathiansBackgroundBrush
import com.bodnar.carpathians.theme.CarpathiansColors
import com.bodnar.carpathians.ui.adaptive.ScreenLayout
import com.bodnar.carpathians.ui.adaptive.currentScreenLayout
import com.bodnar.carpathians.ui.components.AppLanguageSwitcher
import com.bodnar.carpathians.ui.components.AppSnackbarHost
import com.bodnar.carpathians.ui.components.BrandLogo
import com.bodnar.carpathians.ui.components.FitText
import com.bodnar.carpathians.ui.components.message
import com.bodnar.carpathians.ui.components.showMessage
import com.bodnar.carpathians.ui.peaks.PeaksListDetail
import com.bodnar.carpathians.ui.peaks.PeaksViewModel
import com.bodnar.carpathians.ui.favorites.FavoritesTab
import com.bodnar.carpathians.ui.favorites.FavoritesViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onNavigateToAuth: () -> Unit,
    onNavigateToRoutes: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
    peaksViewModel: PeaksViewModel = koinViewModel(),
    favoritesViewModel: FavoritesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is HomeEffect.ShowError -> snackbarHostState.showMessage(getString(effect.error.message), isError = true)
            HomeEffect.NavigateToAuth -> onNavigateToAuth()
            HomeEffect.NavigateToRoutes -> onNavigateToRoutes()
            HomeEffect.NavigateToOnboarding -> onNavigateToOnboarding()
        }
    }

    HomeScreen(
        state = state,
        onIntent = viewModel::onIntent,
        peaksViewModel = peaksViewModel,
        favoritesViewModel = favoritesViewModel,
        snackbarHostState = snackbarHostState,
        layout = currentScreenLayout(),
    )
}

@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    peaksViewModel: PeaksViewModel,
    favoritesViewModel: FavoritesViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    layout: ScreenLayout = ScreenLayout.Compact,
) {
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(HomeTab.Peaks) }

    Box(modifier.fillMaxSize().background(CarpathiansBackgroundBrush)) {
        Column(Modifier.fillMaxSize()) {
            HomeTopBar(
                greeting = state.user?.firstName?.ifBlank { state.user?.username }
                    ?: state.user?.username,
                onIntent = onIntent,
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    HomeTab.Peaks -> PeaksListDetail(
                        viewModel = peaksViewModel,
                        layout = layout,
                        favoriteIds = favoriteIds,
                        onToggleFavorite = favoritesViewModel::toggle,
                        modifier = Modifier.fillMaxSize(),
                    )

                    HomeTab.Saved -> FavoritesTab(
                        viewModel = favoritesViewModel,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            HomeBottomBar(
                selected = tab,
                savedCount = favoriteIds.size,
                onSelect = { tab = it },
            )
        }

        AppSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        )
    }
}

private enum class HomeTab { Peaks, Saved }

@Composable
private fun HomeBottomBar(
    selected: HomeTab,
    savedCount: Int,
    onSelect: (HomeTab) -> Unit,
) {
    NavigationBar(
        containerColor = CarpathiansColors.OverlayStrong,
        contentColor = CarpathiansColors.White,
    ) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = CarpathiansColors.Primary,
            selectedTextColor = CarpathiansColors.Primary,
            unselectedIconColor = CarpathiansColors.TextNav,
            unselectedTextColor = CarpathiansColors.TextMuted,
            indicatorColor = CarpathiansColors.GlassHover,
        )
        NavigationBarItem(
            selected = selected == HomeTab.Peaks,
            onClick = { onSelect(HomeTab.Peaks) },
            icon = { Text("⛰", style = MaterialTheme.typography.titleMedium) },
            label = { Text(stringResource(Res.string.tab_peaks), maxLines = 1) },
            colors = itemColors,
        )
        NavigationBarItem(
            selected = selected == HomeTab.Saved,
            onClick = { onSelect(HomeTab.Saved) },
            icon = {
                Text(
                    text = if (savedCount > 0) "★ $savedCount" else "☆",
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            label = { Text(stringResource(Res.string.tab_saved), maxLines = 1) },
            colors = itemColors,
        )
    }
}

@Composable
private fun HomeTopBar(
    greeting: String?,
    onIntent: (HomeIntent) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(CarpathiansColors.OverlayStrong)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandLogo(Modifier.weight(1f).padding(end = 8.dp))
            AppLanguageSwitcher()
            TextButton(onClick = { onIntent(HomeIntent.Logout) }) {
                Text(
                    text = stringResource(Res.string.home_logout),
                    style = MaterialTheme.typography.titleSmall,
                    color = CarpathiansColors.TextNav,
                    maxLines = 1,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (greeting != null) {
                FitText(
                    text = stringResource(Res.string.home_greeting, greeting),
                    style = MaterialTheme.typography.titleMedium,
                    color = CarpathiansColors.White,
                    textAlign = TextAlign.Start,
                    minFontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            TextButton(onClick = { onIntent(HomeIntent.ReplayOnboarding) }) {
                Text(
                    text = stringResource(Res.string.home_replay_onboarding),
                    style = MaterialTheme.typography.labelLarge,
                    color = CarpathiansColors.TextNav,
                    maxLines = 1,
                )
            }
            TextButton(onClick = { onIntent(HomeIntent.OpenRoutes) }) {
                Text(
                    text = stringResource(Res.string.home_routes),
                    style = MaterialTheme.typography.labelLarge,
                    color = CarpathiansColors.Primary,
                    maxLines = 1,
                )
            }
        }
    }
}
