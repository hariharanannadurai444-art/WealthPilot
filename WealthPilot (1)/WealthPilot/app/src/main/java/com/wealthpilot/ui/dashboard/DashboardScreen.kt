package com.wealthpilot.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpilot.data.model.AssetType
import com.wealthpilot.data.model.FinanceState
import com.wealthpilot.ui.*
import com.wealthpilot.ui.theme.*
import com.wealthpilot.viewmodel.FinanceViewModel

@Composable
fun DashboardScreen(vm: FinanceViewModel) {
    val state by vm.state.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("WealthPilot", color = PrimaryGreen, fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("Your Financial Dashboard", color = TextSecondary, fontSize = 13.sp)
            }
            IconButton(onClick = { showEditDialog = true }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary)
            }
        }

        // ── Net Worth Hero Card ───────────────────────────────────────────────
        NetWorthCard(state)

        // ── 2-column quick stats ──────────────────────────────────────────────
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label     = "💳 Bank Balance",
                value     = state.bankBalance.toRupee(),
                subLabel  = "Monthly Income: ${state.monthlyIncome.toRupee()}",
                modifier  = Modifier.weight(1f)
            )
            StatCard(
                label    = "💰 Available Cash",
                value    = state.availableCash.toRupee(),
                valueColor = if (state.availableCash >= 0) ProfitGreen else LossRed,
                subLabel = "After commitments",
                modifier = Modifier.weight(1f)
            )
        }

        // ── Investments Summary ───────────────────────────────────────────────
        SectionHeader("📊 Investments Overview")
        InvestmentSummaryCard(state)

        // ── Asset Allocation ──────────────────────────────────────────────────
        SectionHeader("🧩 Asset Allocation")
        AssetAllocationCard(state)

        // ── Expenses Summary ──────────────────────────────────────────────────
        SectionHeader("📋 Monthly Budget")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label    = "Budgeted",
                value    = state.totalBudgeted.toRupee(),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label      = "Spent",
                value      = state.totalActualSpend.toRupee(),
                valueColor = if (state.totalActualSpend <= state.totalBudgeted) ProfitGreen else LossRed,
                modifier   = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(80.dp)) // Bottom nav clearance
    }

    if (showEditDialog) {
        EditBalanceDialog(
            currentBalance = state.bankBalance,
            currentIncome  = state.monthlyIncome,
            onConfirm      = { bal, inc ->
                vm.updateBankBalance(bal)
                vm.updateMonthlyIncome(inc)
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }
}

@Composable
private fun NetWorthCard(state: FinanceState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF003D20), Color(0xFF0A2540)))
            )
            .padding(20.dp)
    ) {
        Column {
            Text("Total Net Worth", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(state.netWorth.toRupee(), color = PrimaryGreen, fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PnLBadge(state.totalProfitLoss, if (state.totalBuyValue > 0)
                    (state.totalProfitLoss / state.totalBuyValue) * 100 else 0.0)
                Text("vs cost basis", color = TextSecondary, fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.CenterVertically))
            }
        }
    }
}

@Composable
private fun InvestmentSummaryCard(state: FinanceState) {
    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Current Value", color = TextSecondary, fontSize = 13.sp)
                Text(state.totalInvestedValue.toRupee(), color = TextPrimary,
                    fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Invested (cost)", color = TextSecondary, fontSize = 13.sp)
                Text(state.totalBuyValue.toRupee(), color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            Divider(color = SurfaceDark)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Total P&L", color = TextSecondary, fontSize = 13.sp)
                PnLBadge(
                    state.totalProfitLoss,
                    if (state.totalBuyValue > 0) (state.totalProfitLoss / state.totalBuyValue) * 100 else 0.0
                )
            }
        }
    }
}

@Composable
private fun AssetAllocationCard(state: FinanceState) {
    val byType = state.investmentsByType()
    val total  = state.totalInvestedValue.coerceAtLeast(1.0)

    val items = listOf(
        Triple(AssetType.STOCK,       "📈 Stocks",       AccentBlue),
        Triple(AssetType.MUTUAL_FUND, "💼 Mutual Funds", PrimaryGreen),
        Triple(AssetType.GOLD,        "🥇 Gold/Silver",  GoldYellow),
        Triple(AssetType.BOND,        "📄 Bonds",        Color(0xFF7C4DFF)),
        Triple(AssetType.CRYPTO,      "₿ Crypto",        Color(0xFFFF6D00)),
        Triple(AssetType.OTHER,       "💰 Other",        TextSecondary)
    ).filter { (type, _, _) -> (byType[type] ?: 0.0) > 0 }

    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { (type, label, color) ->
                val value = byType[type] ?: 0.0
                val pct   = (value / total * 100).toFloat()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.width(130.dp))
                    LinearProgressIndicator(
                        progress = { pct / 100f },
                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = color, trackColor = SurfaceDark
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${pct.toInt()}%", color = TextSecondary, fontSize = 11.sp,
                        modifier = Modifier.width(32.dp))
                }
            }
            if (items.isEmpty()) EmptyState("📊", "Add investments to see allocation")
        }
    }
}

@Composable
private fun EditBalanceDialog(
    currentBalance: Double,
    currentIncome:  Double,
    onConfirm: (Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var balStr by remember { mutableStateOf(currentBalance.toInt().toString()) }
    var incStr by remember { mutableStateOf(currentIncome.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardDark,
        title   = { Text("Update Financials", color = TextPrimary) },
        text    = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = balStr,
                    onValueChange = { balStr = it },
                    label = { Text("Bank Balance (₹)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = TextSecondary,
                        focusedLabelColor = PrimaryGreen,
                        unfocusedLabelColor = TextSecondary
                    )
                )
                OutlinedTextField(
                    value = incStr,
                    onValueChange = { incStr = it },
                    label = { Text("Monthly Income (₹)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = TextSecondary,
                        focusedLabelColor = PrimaryGreen,
                        unfocusedLabelColor = TextSecondary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(balStr.toDoubleOrNull() ?: currentBalance,
                          incStr.toDoubleOrNull() ?: currentIncome)
            }) { Text("Save", color = PrimaryGreen) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

// Color alias for use inside this file
private val Color.Companion.invoke get() = Color
private fun Color(hex: Long) = Color(hex.toInt())
