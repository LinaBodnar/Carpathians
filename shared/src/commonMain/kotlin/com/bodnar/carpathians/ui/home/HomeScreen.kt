package com.bodnar.carpathians.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.bodnar.carpathians.ui.recipes.RecipesListDetail
import com.bodnar.carpathians.ui.recipes.RecipesViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onNavigateToAuth: () -> Unit,
    onNavigateToRoutes: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
    recipesViewModel: RecipesViewModel = koinViewModel(),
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
        recipesViewModel = recipesViewModel,
        snackbarHostState = snackbarHostState,
        layout = currentScreenLayout(),
    )
}

@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    recipesViewModel: RecipesViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    layout: ScreenLayout = ScreenLayout.Compact,
) {
    Box(modifier.fillMaxSize().background(CarpathiansBackgroundBrush)) {
        Column(Modifier.fillMaxSize()) {
            HomeTopBar(
                greeting = state.user?.firstName?.ifBlank { state.user?.username }
                    ?: state.user?.username,
                onIntent = onIntent,
            )
            RecipesListDetail(
                viewModel = recipesViewModel,
                layout = layout,
                modifier = Modifier.weight(1f).fillMaxWidth(),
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
