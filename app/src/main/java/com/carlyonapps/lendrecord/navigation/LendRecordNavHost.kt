package com.carlyonapps.lendrecord.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.carlyonapps.lendrecord.data.di.AppContainer
import com.carlyonapps.lendrecord.domain.model.LoanDirection
import com.carlyonapps.lendrecord.feature.borrowed.BorrowedScreen
import com.carlyonapps.lendrecord.feature.borrowed.BorrowedViewModel
import com.carlyonapps.lendrecord.feature.home.HomeScreen
import com.carlyonapps.lendrecord.feature.home.HomeViewModel
import com.carlyonapps.lendrecord.feature.lent.LentScreen
import com.carlyonapps.lendrecord.feature.lent.LentViewModel
import com.carlyonapps.lendrecord.feature.people.PeopleScreen
import com.carlyonapps.lendrecord.feature.people.PeopleViewModel
import com.carlyonapps.lendrecord.feature.people.PersonDetailScreen
import com.carlyonapps.lendrecord.feature.people.PersonDetailViewModel
import com.carlyonapps.lendrecord.feature.records.*
import com.carlyonapps.lendrecord.feature.settings.SettingsScreen
import com.carlyonapps.lendrecord.feature.settings.SettingsViewModel
import com.carlyonapps.lendrecord.feature.stats.StatisticsScreen
import com.carlyonapps.lendrecord.feature.stats.StatisticsViewModel

@Composable
fun LendRecordNavHost(navController: NavHostController, container: AppContainer, deepLinkRecordId: String? = null) {
    // A tapped reminder notification relaunches the app with this extra —
    // jump straight to that record once the graph exists.
    LaunchedEffect(deepLinkRecordId) {
        if (deepLinkRecordId != null) {
            navController.navigate(LendRecordDestination.RecordDetail.routeFor(deepLinkRecordId))
        }
    }

    Scaffold(
        bottomBar = { LendRecordBottomBar(navController) }
    ) { padding ->
        NavHost(navController = navController, startDestination = LendRecordDestination.Home.route, modifier = Modifier.padding(padding)) {

            composable(LendRecordDestination.Home.route) {
                val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory(container.loanRepository, container.activityRepository))
                HomeScreen(
                    viewModel = vm,
                    onViewLent = { navController.navigate(LendRecordDestination.Lent.route) },
                    onViewBorrowed = { navController.navigate(LendRecordDestination.Borrowed.route) },
                    onViewDueSoon = { navController.navigate(LendRecordDestination.Lent.route) },
                    onViewOverdue = { navController.navigate(LendRecordDestination.Lent.route) },
                    onLendSomething = { navController.navigate(LendRecordDestination.AddRecord.routeFor("LENT")) },
                    onBorrowSomething = { navController.navigate(LendRecordDestination.AddRecord.routeFor("BORROWED")) },
                    onAddPerson = { navController.navigate(LendRecordDestination.People.route) },
                    onOpenRecord = { id -> navController.navigate(LendRecordDestination.RecordDetail.routeFor(id)) },
                    onViewStatistics = { navController.navigate(LendRecordDestination.Statistics.route) },
                )
            }

            composable(LendRecordDestination.Lent.route) {
                val vm: LentViewModel = viewModel(factory = LentViewModel.Factory(container.loanRepository))
                LentScreen(vm, onOpenRecord = { id -> navController.navigate(LendRecordDestination.RecordDetail.routeFor(id)) })
            }

            composable(LendRecordDestination.Borrowed.route) {
                val vm: BorrowedViewModel = viewModel(factory = BorrowedViewModel.Factory(container.loanRepository))
                BorrowedScreen(vm, onOpenRecord = { id -> navController.navigate(LendRecordDestination.RecordDetail.routeFor(id)) })
            }

            composable(LendRecordDestination.People.route) {
                val vm: PeopleViewModel = viewModel(factory = PeopleViewModel.Factory(container.personRepository))
                PeopleScreen(vm, onOpenPerson = { id -> navController.navigate(LendRecordDestination.PersonDetail.routeFor(id)) })
            }

            composable(
                LendRecordDestination.PersonDetail.route,
                arguments = listOf(navArgument("personId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val personId = backStackEntry.arguments?.getString("personId")!!
                val vm: PersonDetailViewModel = viewModel(factory = PersonDetailViewModel.Factory(personId, container.personRepository, container.loanRepository))
                PersonDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenRecord = { id -> navController.navigate(LendRecordDestination.RecordDetail.routeFor(id)) },
                )
            }

            composable(LendRecordDestination.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(
                        container.reminderPreferencesRepository,
                        container.themePreferencesRepository,
                        container.appLockPreferencesRepository,
                        container.backupRepository,
                        container.loanRepository,
                        container.billingRepository,
                    ),
                )
                SettingsScreen(vm)
            }

            composable(LendRecordDestination.Statistics.route) {
                val vm: StatisticsViewModel = viewModel(factory = StatisticsViewModel.Factory(container.loanRepository))
                StatisticsScreen(vm, onBack = { navController.popBackStack() })
            }

            composable(
                LendRecordDestination.AddRecord.route,
                arguments = listOf(navArgument("direction") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { backStackEntry ->
                val directionArg = backStackEntry.arguments?.getString("direction")
                val initialDirection = when (directionArg) { "LENT" -> LoanDirection.LENT; "BORROWED" -> LoanDirection.BORROWED; else -> null }
                val vm: AddRecordViewModel = viewModel(factory = AddRecordViewModel.Factory(container.loanRepository, container.photoRepository, container.personRepository))
                AddRecordScreen(
                    viewModel = vm,
                    initialDirection = initialDirection,
                    onSaved = { id ->
                        navController.navigate(LendRecordDestination.RecordDetail.routeFor(id)) {
                            popUpTo(LendRecordDestination.Home.route)
                        }
                    },
                    onCancel = { navController.popBackStack() },
                )
            }

            composable(
                LendRecordDestination.RecordDetail.route,
                arguments = listOf(navArgument("recordId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getString("recordId")!!
                val vm: RecordDetailViewModel = viewModel(factory = RecordDetailViewModel.Factory(recordId, container.loanRepository, container.photoRepository, container.activityRepository))
                RecordDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onMarkReturned = { navController.navigate(LendRecordDestination.ReturnRecord.routeFor(recordId)) },
                )
            }

            composable(
                LendRecordDestination.ReturnRecord.route,
                arguments = listOf(navArgument("recordId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getString("recordId")!!
                val vm: RecordDetailViewModel = viewModel(factory = RecordDetailViewModel.Factory(recordId, container.loanRepository, container.photoRepository, container.activityRepository))
                ReturnRecordScreen(
                    viewModel = vm,
                    onDone = { navController.popBackStack(LendRecordDestination.Home.route, inclusive = false) },
                    onCancel = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun LendRecordBottomBar(navController: NavHostController) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route

    NavigationBar {
        val items = listOf(
            Triple(LendRecordDestination.Home, Icons.Default.Home, "Home"),
            Triple(LendRecordDestination.Lent, Icons.Default.Upload, "Lent"),
            Triple(LendRecordDestination.Borrowed, Icons.Default.Download, "Borrowed"),
            Triple(LendRecordDestination.People, Icons.Default.People, "People"),
            Triple(LendRecordDestination.Settings, Icons.Default.Settings, "Settings"),
        )
        items.forEach { (dest, icon, label) ->
            NavigationBarItem(
                selected = currentRoute == dest.route,
                onClick = {
                    navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, label) },
                label = { Text(label) },
            )
        }
    }
}
