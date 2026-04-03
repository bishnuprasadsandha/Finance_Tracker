package com.fibermax.myapplication.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fibermax.myapplication.ui.screens.addexpense.AddEditExpenseScreen
import com.fibermax.myapplication.ui.screens.budget.BudgetScreen
import com.fibermax.myapplication.ui.screens.dashboard.DashboardScreen
import com.fibermax.myapplication.ui.screens.expenses.ExpenseListScreen
import com.fibermax.myapplication.ui.screens.insights.InsightsScreen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Home, Screen.Dashboard.route),
    BottomNavItem("Expenses", Icons.Default.AccountBalanceWallet, Screen.ExpenseList.route),
    BottomNavItem("Budget", Icons.Default.Savings, Screen.Budget.route),
    BottomNavItem("Insights", Icons.Default.Analytics, Screen.Insights.route)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                    onViewAllExpenses = { navController.navigate(Screen.ExpenseList.route) },
                    onExpenseClick = { id -> navController.navigate(Screen.EditExpense.createRoute(id)) }
                )
            }

            composable(Screen.ExpenseList.route) {
                ExpenseListScreen(
                    onBack = { navController.popBackStack() },
                    onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                    onExpenseClick = { id -> navController.navigate(Screen.EditExpense.createRoute(id)) }
                )
            }

            composable(Screen.AddExpense.route) {
                AddEditExpenseScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditExpense.route,
                arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
            ) { backStackEntry ->
                val expenseId = backStackEntry.arguments?.getLong("expenseId")
                AddEditExpenseScreen(
                    expenseId = expenseId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Budget.route) {
                BudgetScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Insights.route) {
                InsightsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
