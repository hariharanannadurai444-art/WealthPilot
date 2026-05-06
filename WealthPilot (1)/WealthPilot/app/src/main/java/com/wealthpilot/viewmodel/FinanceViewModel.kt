package com.wealthpilot.viewmodel

import androidx.lifecycle.ViewModel
import com.wealthpilot.data.model.*
import com.wealthpilot.data.repository.FinanceRepository
import kotlinx.coroutines.flow.StateFlow

class FinanceViewModel : ViewModel() {

    val state: StateFlow<FinanceState> = FinanceRepository.state

    // ── Settings ──────────────────────────────────────────────────────────────

    fun updateBankBalance(amount: Double) = FinanceRepository.updateBankBalance(amount)
    fun updateMonthlyIncome(amount: Double) = FinanceRepository.updateMonthlyIncome(amount)

    // ── Investments ───────────────────────────────────────────────────────────

    fun addInvestment(inv: Investment) = FinanceRepository.addInvestment(inv)
    fun removeInvestment(id: Long) = FinanceRepository.removeInvestment(id)
    fun updateInvestment(inv: Investment) = FinanceRepository.updateInvestment(inv)

    // ── Expenses ──────────────────────────────────────────────────────────────

    fun addExpense(exp: Expense) = FinanceRepository.addExpense(exp)
    fun removeExpense(id: Long) = FinanceRepository.removeExpense(id)
    fun updateExpense(exp: Expense) = FinanceRepository.updateExpense(exp)

    // ── AI Advice Engine ──────────────────────────────────────────────────────

    fun generateAdvice(state: FinanceState): List<AdviceCard> {
        val advice = mutableListOf<AdviceCard>()
        val available = state.availableCash
        val byType = state.investmentsByType()
        val equityPct = ((byType[AssetType.STOCK] ?: 0.0) + (byType[AssetType.MUTUAL_FUND] ?: 0.0)) /
                state.totalInvestedValue.coerceAtLeast(1.0) * 100
        val goldPct = (byType[AssetType.GOLD] ?: 0.0) / state.totalInvestedValue.coerceAtLeast(1.0) * 100

        // Cash surplus advice
        when {
            available > 50000 -> advice.add(
                AdviceCard(
                    "💼 Strong Cash Surplus",
                    "You have ₹${available.toInt().fmt()} free. Consider investing ₹20,000–₹30,000 in a diversified equity mutual fund via SIP.",
                    AdviceType.OPPORTUNITY
                )
            )
            available > 20000 -> advice.add(
                AdviceCard(
                    "💰 Moderate Surplus",
                    "₹${available.toInt().fmt()} available. A ₹10,000 SIP or recurring gold investment could grow this steadily.",
                    AdviceType.OPPORTUNITY
                )
            )
            available < 5000 -> advice.add(
                AdviceCard(
                    "⚠️ Low Liquid Cash",
                    "Your free cash is low (₹${available.toInt().fmt()}). Pause discretionary spending and avoid new investments until you rebuild a buffer.",
                    AdviceType.WARNING
                )
            )
        }

        // Equity concentration
        if (equityPct > 75) advice.add(
            AdviceCard(
                "📊 High Equity Exposure",
                "Equity is ${equityPct.toInt()}% of your portfolio. Consider rebalancing — add 10–15% in gold or bonds for stability.",
                AdviceType.REBALANCE
            )
        )

        // Low gold allocation
        if (goldPct < 10 && state.totalInvestedValue > 50000) advice.add(
            AdviceCard(
                "🥇 Underweight in Gold",
                "Gold is only ${goldPct.toInt()}% of your portfolio. A 10–15% allocation in digital gold acts as a strong inflation hedge.",
                AdviceType.OPPORTUNITY
            )
        )

        // Budget overruns
        val overBudgetExpenses = state.expenses.filter { it.isOverBudget }
        if (overBudgetExpenses.isNotEmpty()) {
            val categories = overBudgetExpenses.joinToString(", ") { it.name }
            advice.add(
                AdviceCard(
                    "🔴 Over-Budget Categories",
                    "$categories exceeded budget this month. Cutting these down could free ₹${overBudgetExpenses.sumOf { it.actual - it.budgeted }.toInt().fmt()} extra.",
                    AdviceType.WARNING
                )
            )
        }

        // Savings rate
        val savingsRate = if (state.monthlyIncome > 0)
            (state.availableCash / state.monthlyIncome) * 100 else 0.0
        if (savingsRate < 20 && state.monthlyIncome > 0) advice.add(
            AdviceCard(
                "📉 Low Savings Rate",
                "You're saving ${savingsRate.toInt()}% of income. Aim for at least 20–30% to build long-term wealth.",
                AdviceType.WARNING
            )
        ) else if (savingsRate >= 30 && state.monthlyIncome > 0) advice.add(
            AdviceCard(
                "🌟 Excellent Savings Rate",
                "You're saving ${savingsRate.toInt()}% of income — great discipline! Channel this into index funds or PPF for compounding.",
                AdviceType.POSITIVE
            )
        )

        // P&L check
        val losingInvestments = state.investments.filter { !it.isProfit && it.profitLossPct < -10 }
        if (losingInvestments.isNotEmpty()) advice.add(
            AdviceCard(
                "📉 Underperforming Assets",
                "${losingInvestments.joinToString(", ") { it.name }} are down over 10%. Review whether to hold, average down, or exit.",
                AdviceType.REBALANCE
            )
        )

        if (advice.isEmpty()) advice.add(
            AdviceCard(
                "✅ Portfolio Looks Healthy",
                "Your finances are well balanced. Keep tracking monthly to stay on course.",
                AdviceType.POSITIVE
            )
        )

        return advice
    }
}

fun Int.fmt(): String {
    return "%,d".format(this)
}

data class AdviceCard(
    val title: String,
    val body: String,
    val type: AdviceType
)

enum class AdviceType { OPPORTUNITY, WARNING, REBALANCE, POSITIVE }
