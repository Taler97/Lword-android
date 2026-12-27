package com.retain.word.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.retain.word.AppContainer
import com.retain.word.ui.components.MainTab
import com.retain.word.ui.placeholder.DemoEntryScreen
import com.retain.word.ui.placeholder.PlaceholderScreen
import com.retain.word.ui.read.ReadDiscoveryScreen
import com.retain.word.ui.reader.ReaderScreen
import com.retain.word.ui.today.TodayScreen
import com.retain.word.ui.word.WordDetailScreen
import kotlinx.serialization.Serializable

@Serializable data object TodayRoute
@Serializable data object ReadDiscoveryRoute
@Serializable data object NotebookRoute
@Serializable data object ProfileRoute
@Serializable data object DemoRoute
@Serializable data class WordDetailRoute(val withNextAction: Boolean = false)
@Serializable data object ReaderRoute

/**
 * Single activity navigation. Today is the launch destination; the four reviewed layouts are
 * also reachable from the neutral 「我的」 placeholder via the in-app demo entry.
 */
@Composable
fun RetainApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = remember(container) {
        RetainViewModelFactory(container.studyRepository, container.wordSpeaker)
    }

    NavHost(navController = navController, startDestination = TodayRoute) {
        composable<TodayRoute> { entry ->
            val vm: TodayViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            val state by vm.state.collectAsStateWithLifecycle()
            TodayScreen(
                state = state,
                onStartStudy = { navController.navigate(WordDetailRoute(withNextAction = true)) },
                onOpenKillList = {},
                onManageBook = {},
                onSelectTab = { navController.navigateToMainTab(it) },
            )
        }
        composable<ReadDiscoveryRoute> { entry ->
            val vm: ReadDiscoveryViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            val state by vm.state.collectAsStateWithLifecycle()
            ReadDiscoveryScreen(
                state = state,
                onStartReading = {},
                onNextPage = {},
                onSelectTab = { navController.navigateToMainTab(it) },
            )
        }
        composable<NotebookRoute> {
            PlaceholderScreen(
                pageName = "生词本",
                currentTab = MainTab.Notebook,
                onSelectTab = { navController.navigateToMainTab(it) },
            )
        }
        composable<ProfileRoute> {
            PlaceholderScreen(
                pageName = "我的",
                currentTab = MainTab.Me,
                onSelectTab = { navController.navigateToMainTab(it) },
                onOpenDemoEntry = { navController.navigate(DemoRoute) },
            )
        }
        composable<DemoRoute> {
            DemoEntryScreen(
                onBack = { navController.popBackStack() },
                onOpenToday = { navController.navigate(TodayRoute) },
                onOpenReadDiscovery = { navController.navigate(ReadDiscoveryRoute) },
                onOpenWordDetail = { navController.navigate(WordDetailRoute(withNextAction = false)) },
                onOpenReader = { navController.navigate(ReaderRoute) },
            )
        }
        composable<WordDetailRoute> { entry ->
            val route = entry.toRoute<WordDetailRoute>()
            val vm: WordDetailViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            val state by vm.state.collectAsStateWithLifecycle()
            WordDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSelectTab = vm::selectTab,
                onSpeak = vm::speak,
                onNext = if (route.withNextAction) {
                    { navController.popBackStack() }
                } else {
                    null
                },
            )
        }
        composable<ReaderRoute> { entry ->
            val vm: ReaderViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            val state by vm.state.collectAsStateWithLifecycle()
            ReaderScreen(
                state = state,
                onCloseSheet = { navController.popBackStack() },
            )
        }
    }
}

private fun NavHostController.navigateToMainTab(tab: MainTab) {
    val route: Any = when (tab) {
        MainTab.Today -> TodayRoute
        MainTab.Read -> ReadDiscoveryRoute
        MainTab.Notebook -> NotebookRoute
        MainTab.Me -> ProfileRoute
    }
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
