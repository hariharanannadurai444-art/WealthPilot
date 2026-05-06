package com.wealthpilot.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpilot.data.model.Expense
import com.wealthpilot.data.model.ExpenseCategory
import com.wealthpilot.ui.*
import com.wealthpilot.ui.investments.WpTextField
import com.wealthpilot.ui.investments.fieldColors
import com.wealthpilot.ui.theme.*
import com.wealthpilot.viewmodel.FinanceViewModel

@Composable
fun ExpensesScreen(vm: FinanceViewModel) {
    val state by vm.state.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    val overBudgetCount = state.expenses.count { it.isOverBudget }

    Scaffold(
        containerColor = PrimaryDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryGreen,
                contentColor   = PrimaryDark
            ) { Icon(Icons.Default.Add, "Add Expense") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .background(PrimaryDark)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("Monthly Expenses", color = TextPrimary, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold)
                Text("${state.expenses.size} commitments · $overBudgetCount over budget",
                    color = if (overBudgetCount > 0) LossRed else TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }

            // Summary row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label    = "Total Budget",
                        value    = state.totalBudgeted.toRupee(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label      = "Total Spent",
                        value      = state.totalActualSpend.toRupee(),
                        valueColor = if (state.totalActualSpend > state.totalBudgeted) LossRed else ProfitGreen,
                        modifier   = Modifier.weight(1f)
                    )
                }
            }

            item { SectionHeader("📋 All Commitments") }

            items(state.expenses, key = { it.id }) { expense ->
                ExpenseCard(expense, onDelete = { vm.removeExpense(expense.id) })
            }

            if (state.expenses.isEmpty()) {
                item { EmptyState("📋", "No expenses yet. Tap + to add one.") }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            onAdd     = { vm.addExpense(it); showAddDialog = false },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun ExpenseCard(expense: Expense, onDelete: () -> Unit) {
    val statusColor = when {
        expense.isOverBudget      -> LossRed
        expense.variance < 500.0  -> GoldYellow
        else                       -> ProfitGreen
    }

    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(expense.category.emoji, fontSize = 20.sp)
                    Column {
                        Text(expense.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(expense.category.label, color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (expense.isOverBudget) {
                        Surface(color = LossRed.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                            Text("Over budget", color = LossRed, fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete",
                            tint = LossRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            BudgetBar(expense.budgeted, expense.actual)

            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val sign = if (expense.isOverBudget) "Over" else "Saved"
                Text("$sign: ${expense.variance.toRupee()}", color = statusColor, fontSize = 12.sp,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseDialog(onAdd: (Expense) -> Unit, onDismiss: () -> Unit) {
    var name     by remember { mutableStateOf("") }
    var budgeted by remember { mutableStateOf("") }
    var actual   by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.RENT) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardDark,
        title = { Text("Add Expense", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = "${category.emoji} ${category.label}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = fieldColors()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                        containerColor = SurfaceDark) {
                        ExpenseCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text    = { Text("${cat.emoji} ${cat.label}", color = TextPrimary) },
                                onClick = { category = cat; expanded = false }
                            )
                        }
                    }
                }
                WpTextField("Description", name) { name = it }
                WpTextField("Budgeted Amount (₹)", budgeted) { budgeted = it }
                WpTextField("Actual Spent (₹)", actual) { actual = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onAdd(
                    Expense(
                        name      = name.ifBlank { "Unnamed" },
                        category  = category,
                        budgeted  = budgeted.toDoubleOrNull() ?: 0.0,
                        actual    = actual.toDoubleOrNull() ?: 0.0
                    )
                )
            }) { Text("Add", color = PrimaryGreen, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
