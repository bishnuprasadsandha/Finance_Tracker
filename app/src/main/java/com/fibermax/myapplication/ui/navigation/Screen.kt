package com.fibermax.myapplication.ui.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object ExpenseList : Screen("expense_list")
    data object AddExpense : Screen("add_expense")
    data object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(expenseId: Long) = "edit_expense/$expenseId"
    }
    data object Budget : Screen("budget")
    data object Insights : Screen("insights")
}
