package com.fibermax.myapplication.ui.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fibermax.myapplication.ui.components.CategoryBreakdownChart
import com.fibermax.myapplication.ui.components.ExpenseCard
import com.fibermax.myapplication.ui.components.StatCard
import com.fibermax.myapplication.ui.components.formatCurrency
import com.fibermax.myapplication.ui.theme.DangerRed
import com.fibermax.myapplication.ui.theme.SuccessGreen
import com.fibermax.myapplication.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddExpense: () -> Unit,
    onViewAllExpenses: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val totalSpending by viewModel.totalMonthlySpending.collectAsState(initial = 0.0)
    val categorySpending by viewModel.categorySpending.collectAsState(initial = emptyList())
    val recentExpenses by viewModel.recentExpenses.collectAsState(initial = emptyList())
    val budget by viewModel.currentBudget.collectAsState(initial = null)

    val currentMonth = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            .format(Calendar.getInstance().time)
    }

    val spending = totalSpending ?: 0.0
    val budgetAmount = budget?.amount ?: 0.0
    val budgetProgress = if (budgetAmount > 0) (spending / budgetAmount).toFloat().coerceIn(0f, 1.5f) else 0f
    val remaining = budgetAmount - spending

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Hello!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentMonth,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Stats row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Spent",
                        value = formatCurrency(spending),
                        icon = Icons.Default.AccountBalanceWallet,
                        iconTint = DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    if (budgetAmount > 0) {
                        StatCard(
                            title = if (remaining >= 0) "Remaining" else "Over Budget",
                            value = formatCurrency(kotlin.math.abs(remaining)),
                            icon = Icons.Default.Savings,
                            iconTint = if (remaining >= 0) SuccessGreen else DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        StatCard(
                            title = "Transactions",
                            value = "${recentExpenses.size}",
                            icon = Icons.Default.TrendingUp,
                            iconTint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Budget progress
            if (budgetAmount > 0) {
                item {
                    BudgetProgressCard(
                        spent = spending,
                        budget = budgetAmount,
                        progress = budgetProgress
                    )
                }
            }

            // Category breakdown chart
            if (categorySpending.isNotEmpty()) {
                item {
                    CategoryBreakdownChart(
                        categorySpending = categorySpending,
                        totalSpending = spending
                    )
                }
            }

            // Recent expenses
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Expenses",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onViewAllExpenses) {
                        Text("View All")
                    }
                }
            }

            if (recentExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No expenses yet",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tap + to add your first expense",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(recentExpenses, key = { it.id }) { expense ->
                    ExpenseCard(
                        expense = expense,
                        onClick = { onExpenseClick(expense.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun BudgetProgressCard(
    spent: Double,
    budget: Double,
    progress: Float
) {
    var animTarget by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = tween(durationMillis = 600),
        label = "budget_progress"
    )
    LaunchedEffect(progress) { animTarget = progress.coerceAtMost(1f) }

    val progressColor = when {
        progress >= 1f -> DangerRed
        progress >= 0.8f -> WarningAmber
        else -> SuccessGreen
    }

    val statusText = when {
        progress >= 1f -> "Budget exceeded!"
        progress >= 0.8f -> "Almost at limit"
        else -> "On track"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Monthly Budget",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = progressColor,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatCurrency(spent)} spent",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "of ${formatCurrency(budget)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
