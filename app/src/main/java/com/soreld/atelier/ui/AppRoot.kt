package com.soreld.atelier.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.soreld.atelier.R
import com.soreld.atelier.data.ProfileRepository
import com.soreld.atelier.ui.clients.ClientDetailScreen
import com.soreld.atelier.ui.clients.ClientListScreen
import com.soreld.atelier.ui.clients.NewClientScreen
import com.soreld.atelier.ui.dashboard.DashboardScreen
import com.soreld.atelier.ui.home.HomeScreen
import com.soreld.atelier.ui.onboarding.OnboardingScreen
import com.soreld.atelier.ui.profile.ProfileScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable

@Serializable data object Home
@Serializable data object Clients
@Serializable data object Orders
@Serializable data object Catalogue
@Serializable data object Dashboard
@Serializable data object Profile
@Serializable data object NewClientRoute
@Serializable data class ClientRoute(val clientId: String)

private data class Tab(val route: Any, @StringRes val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(Home, R.string.tab_home, Icons.Default.Home),
    Tab(Clients, R.string.tab_clients, Icons.Default.People),
    Tab(Orders, R.string.tab_orders, Icons.Default.Checkroom),
    Tab(Catalogue, R.string.tab_catalogue, Icons.Default.PhotoLibrary),
    Tab(Dashboard, R.string.tab_dashboard, Icons.Default.BarChart),
)

@HiltViewModel
class RootViewModel @Inject constructor(repository: ProfileRepository) : ViewModel() {
    /** null = lecture en cours, pour ne pas afficher le démarrage par erreur. */
    val onboarded = repository.profile.map<_, Boolean?> { it.onboarded }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

@Composable
fun AppRoot(viewModel: RootViewModel = hiltViewModel()) {
    val onboarded by viewModel.onboarded.collectAsStateWithLifecycle()
    when (onboarded) {
        null -> Unit
        false -> OnboardingScreen()
        true -> MainNavigation()
    }
}

@Composable
private fun MainNavigation() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination
    val showBar = tabs.any { tab -> current?.hierarchy?.any { it.hasRoute(tab.route::class) } == true }
    val openProfile = { nav.navigate(Profile) }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current?.hasRoute(tab.route::class) == true,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Home, Modifier.padding(padding).consumeWindowInsets(padding)) {
            composable<Home> { HomeScreen(onProfile = openProfile, onNewClient = { nav.navigate(NewClientRoute) }) }
            composable<Clients> {
                ClientListScreen(
                    onProfile = openProfile,
                    onNewClient = { nav.navigate(NewClientRoute) },
                    onOpen = { nav.navigate(ClientRoute(it)) },
                )
            }
            composable<Orders> {
                Screen(stringResource(R.string.tab_orders), onProfile = openProfile) {
                    EmptyState(stringResource(R.string.orders_soon), it)
                }
            }
            composable<Catalogue> {
                Screen(stringResource(R.string.tab_catalogue), onProfile = openProfile) {
                    EmptyState(stringResource(R.string.catalogue_soon), it)
                }
            }
            composable<Dashboard> {
                DashboardScreen(onProfile = openProfile, onOpenClient = { nav.navigate(ClientRoute(it)) })
            }
            composable<Profile> { ProfileScreen(onBack = { nav.popBackStack() }) }
            composable<NewClientRoute> {
                NewClientScreen(
                    onBack = { nav.popBackStack() },
                    onCreated = { id ->
                        nav.popBackStack()
                        nav.navigate(ClientRoute(id))
                    },
                )
            }
            composable<ClientRoute> { ClientDetailScreen(onBack = { nav.popBackStack() }) }
        }
    }
}
