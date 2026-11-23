package com.bodnar.carpathians.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bodnar.carpathians.logging.AppLogger
import com.bodnar.carpathians.ui.auth.AuthRoute
import com.bodnar.carpathians.ui.home.HomeRoute
import com.bodnar.carpathians.ui.routes.RouteDetailsRoute
import com.bodnar.carpathians.ui.routes.RoutesRoute
import com.bodnar.carpathians.ui.onboarding.OnboardingRoute

private val log = AppLogger.withTag("Navigation")

@Composable
fun rememberAppViewModelDecorator(): NavEntryDecorator<NavKey> = rememberViewModelStoreNavEntryDecorator()

@Composable
fun AppNavDisplay(
    backStack: NavBackStack<NavKey>,
    viewModelDecorator: NavEntryDecorator<NavKey>,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.goBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            viewModelDecorator,
        ),
        entryProvider = entryProvider {
            entry<Route.Onboarding> {
                OnboardingRoute(
                    onFinished = {
                        if (backStack.size > 1) backStack.goBack() else backStack.replaceAll(Route.Auth)
                    },
                )
            }
            entry<Route.Auth> {
                AuthRoute(onNavigateToHome = { backStack.replaceAll(Route.Home) })
            }
            entry<Route.Home> {
                HomeRoute(
                    onNavigateToAuth = { backStack.replaceAll(Route.Auth) },
                    onNavigateToRoutes = { backStack.navigate(Route.Routes) },
                    onNavigateToOnboarding = { backStack.navigate(Route.Onboarding) },
                )
            }
            entry<Route.Routes> {
                RoutesRoute(
                    onBack = { backStack.goBack() },
                    onOpenRoute = { id -> backStack.navigate(Route.RouteDetails(id)) },
                )
            }
            entry<Route.RouteDetails> { key ->
                RouteDetailsRoute(routeId = key.routeId, onBack = { backStack.goBack() })
            }
        },
    )
}

fun NavBackStack<NavKey>.navigate(route: Route) {
    if (lastOrNull() == route) return
    log.i { "Navigate: ${lastOrNull()} -> $route" }
    add(route)
}

fun NavBackStack<NavKey>.goBack() {
    if (size > 1) removeAt(lastIndex)
}

fun NavBackStack<NavKey>.replaceAll(route: Route) {
    if (size == 1 && lastOrNull() == route) return
    log.i { "Navigate: ${lastOrNull()} -> $route" }
    add(route)
    removeAll { it != route }
}
