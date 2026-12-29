package app.siagabencana.ui.navigation

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.siagabencana.viewmodel.LocationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.siagabencana.data.findGuide
import app.siagabencana.ui.screens.EmergencyScreen
import app.siagabencana.ui.screens.GuideDetailScreen
import app.siagabencana.ui.screens.GuidesScreen
import app.siagabencana.ui.screens.HomeScreen
import app.siagabencana.ui.screens.KitScreen
import app.siagabencana.ui.screens.QuakeDetailScreen
import app.siagabencana.ui.screens.QuakeListScreen
import app.siagabencana.ui.screens.QuakeMapScreen
import app.siagabencana.ui.theme.LocalExtraColors
import app.siagabencana.viewmodel.QuakeViewModel
import app.siagabencana.viewmodel.SafetyViewModel

object Routes {
    const val HOME = "home"
    const val QUAKES = "quakes"
    const val QUAKE_DETAIL = "quake/{key}"
    fun quake(key: String) = "quake/${Uri.encode(key)}"

    const val QUAKE_MAP = "map/{key}"
    fun quakeMap(key: String) = "map/${Uri.encode(key)}"

    const val GUIDES = "guides"
    const val GUIDE_DETAIL = "guide/{id}"
    fun guide(id: String) = "guide/$id"

    const val KIT = "kit"
    const val EMERGENCY = "emergency"
}

private val topLevelRoutes = setOf(Routes.HOME, Routes.GUIDES, Routes.KIT, Routes.EMERGENCY)

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.HOME, "Beranda", Icons.Rounded.Home),
    TabItem(Routes.GUIDES, "Panduan", Icons.Rounded.MenuBook),
    TabItem(Routes.KIT, "Tas Siaga", Icons.Rounded.Backpack),
    TabItem(Routes.EMERGENCY, "Darurat", Icons.Rounded.Emergency),
)

@Composable
fun SiagaApp(
    quakeVm: QuakeViewModel = viewModel(),
    safetyVm: SafetyViewModel = viewModel(),
    locationVm: LocationViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in topLevelRoutes

    // Keep BMKG data fresh while the app is on screen: refresh the moment the
    // app comes to the foreground and quietly re-poll every AUTO_REFRESH_MS.
    // Polling stops when the app is in the background (no needless battery/data).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, quakeVm) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        var pollJob: Job? = null
        fun startPolling() {
            if (pollJob?.isActive == true) return
            quakeVm.refreshSilently()
            pollJob = scope.launch {
                while (isActive) {
                    delay(QuakeViewModel.AUTO_REFRESH_MS)
                    quakeVm.refreshSilently()
                }
            }
        }
        fun stopPolling() {
            pollJob?.cancel()
            pollJob = null
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> startPolling()
                Lifecycle.Event.ON_STOP -> stopPolling()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            startPolling()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopPolling()
            scope.cancel()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SiagaBottomBar(navController = navController, currentRoute = currentRoute)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                val state by quakeVm.state.collectAsStateWithLifecycle()
                val kitChecked by safetyVm.kitChecked.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    kitChecked = kitChecked,
                    locationVm = locationVm,
                    onRefresh = quakeVm::refresh,
                    onQuakeClick = { quake -> navController.navigate(Routes.quake(quake.key)) },
                    onSeeAllQuakes = { navController.navigate(Routes.QUAKES) },
                    onOpenGuides = { navController.navigateTab(Routes.GUIDES) },
                    onOpenKit = { navController.navigateTab(Routes.KIT) },
                    onOpenEmergency = { navController.navigateTab(Routes.EMERGENCY) },
                )
            }
            composable(Routes.QUAKES) {
                val state by quakeVm.state.collectAsStateWithLifecycle()
                QuakeListScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onRefresh = quakeVm::refresh,
                    onQuakeClick = { quake -> navController.navigate(Routes.quake(quake.key)) },
                )
            }
            composable(
                route = Routes.QUAKE_DETAIL,
                arguments = listOf(navArgument("key") { type = NavType.StringType }),
            ) { entry ->
                val key = entry.arguments?.getString("key").orEmpty()
                val state by quakeVm.state.collectAsStateWithLifecycle()
                val quake = quakeVm.findQuake(key)
                QuakeDetailScreen(
                    quake = quake,
                    waiting = quake == null && (state.loading || state.refreshing),
                    onBack = { navController.popBackStack() },
                    onOpenMap = { navController.navigate(Routes.quakeMap(key)) },
                    onOpenGuide = { navController.navigate(Routes.guide("gempa")) },
                )
            }
            composable(
                route = Routes.QUAKE_MAP,
                arguments = listOf(navArgument("key") { type = NavType.StringType }),
            ) { entry ->
                val key = entry.arguments?.getString("key").orEmpty()
                val state by quakeVm.state.collectAsStateWithLifecycle()
                val quake = quakeVm.findQuake(key)
                QuakeMapScreen(
                    quake = quake,
                    waiting = quake == null && (state.loading || state.refreshing),
                    onBack = { navController.popBackStack() },
                    locationVm = locationVm,
                )
            }
            composable(Routes.GUIDES) {
                GuidesScreen(onGuideClick = { guide -> navController.navigate(Routes.guide(guide.id)) })
            }
            composable(
                route = Routes.GUIDE_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                GuideDetailScreen(
                    guide = findGuide(id),
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.KIT) {
                val kitChecked by safetyVm.kitChecked.collectAsStateWithLifecycle()
                KitScreen(
                    kitChecked = kitChecked,
                    onToggle = safetyVm::toggleKit,
                    onReset = safetyVm::resetKit,
                )
            }
            composable(Routes.EMERGENCY) {
                val contacts by safetyVm.contacts.collectAsStateWithLifecycle()
                EmergencyScreen(
                    contacts = contacts,
                    onAddContact = safetyVm::addContact,
                    onDeleteContact = safetyVm::deleteContact,
                )
            }
        }
    }
}

@Composable
private fun SiagaBottomBar(navController: NavHostController, currentRoute: String?) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    Surface(
        color = extras.navBar,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = colors.outline.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val background by animateColorAsState(
                        targetValue = if (selected) colors.primary else Color.Transparent,
                        label = "navBg",
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        label = "navTint",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(background)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = {
                                    if (!selected) navController.navigateTab(tab.route)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
