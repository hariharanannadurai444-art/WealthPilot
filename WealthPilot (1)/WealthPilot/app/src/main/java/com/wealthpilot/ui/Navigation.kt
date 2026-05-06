package com.wealthpilot.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wealthpilot.ui.advice.AdviceScreen
import com.wealthpilot.ui.dashboard.DashboardScreen
import com.wealthpilot.ui.expenses.ExpensesScreen
import com.wealthpilot.ui.investments.InvestmentsScreen
import com.wealthpilot.ui.theme.*
import com.wealthpilot.viewmodel.FinanceViewModel

// ── Nav destinations ──────────────────────────────────────────────────────────

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard   : Screen("dashboard",   "Dashboard",   Icons.Default.Home)
    object Investments : Screen("investments", "Investments", Icons.Default.TrendingUp)
    object Expenses    : Screen("expenses",    "Expenses",    Icons.Default.Receipt)
    object Advice      : Screen("advice",      "AI Advice",   Icons.Default.AutoAwesome)
}

private val bottomNavItems = listOf(
    Screen.Dashboard, Screen.Investments, Screen.Expenses, Screen.Advice
)

// ── Root app composable ───────────────────────────────────────────────────────

@Composable
fun WealthApp(vm: FinanceViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = PrimaryDark,
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, tonalElevation = 0.dp) {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon     = { Icon(screen.icon, contentDescription = screen.label) },
                        label    = { Text(screen.label, fontSize = androidx.compose.ui.unit.TextUnit.Unspecified) },
                        selected = selected,
                        onClick  = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = PrimaryGreen,
                            selectedTextColor   = PrimaryGreen,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = PrimaryGreen.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Dashboard.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route)   { DashboardScreen(vm) }
            composable(Screen.Investments.route) { InvestmentsScreen(vm) }
            composable(Screen.Expenses.route)    { ExpensesScreen(vm) }
            composable(Screen.Advice.route)      { AdviceScreen(vm) }
        }
    }
}
