package com.wealthpilot.data.model

// ── Investment ────────────────────────────────────────────────────────────────

enum class AssetType(val label: String, val emoji: String) {
    STOCK("Stocks", "📈"),
    MUTUAL_FUND("Mutual Funds", "💼"),
    GOLD("Gold / Silver", "🥇"),
    BOND("Bonds", "📄"),
    CRYPTO("Crypto", "₿"),
    OTHER("Other", "💰")
}

data class Investment(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val assetType: AssetType,
    val quantity: Double,
    val buyPrice: Double,
    val currentPrice: Double
) {
    val buyValue: Double get() = quantity * buyPrice
    val currentValue: Double get() = quantity * currentPrice
    val profitLoss: Double get() = currentValue - buyValue
    val profitLossPct: Double get() = if (buyValue > 0) (profitLoss / buyValue) * 100 else 0.0
    val isProfit: Boolean get() = profitLoss >= 0
}

// ── Expense / Commitment ──────────────────────────────────────────────────────

enum class ExpenseCategory(val label: String, val emoji: String) {
    RENT("Rent", "🏠"),
    EMI("EMI / Loan", "🏦"),
    UTILITIES("Utilities", "💡"),
    GROCERIES("Groceries", "🛒"),
    TRANSPORT("Transport", "🚗"),
    INSURANCE("Insurance", "🛡️"),
    ENTERTAINMENT("Entertainment", "🎬"),
    OTHER("Other", "📦")
}

data class Expense(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val category: ExpenseCategory,
    val budgeted: Double,
    val actual: Double
) {
    val variance: Double get() = budgeted - actual
    val isOverBudget: Boolean get() = actual > budgeted
}

// ── App-wide Finance State ────────────────────────────────────────────────────

data class FinanceState(
    val bankBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val investments: List<Investment> = emptyList(),
    val expenses: List<Expense> = emptyList()
) {
    val totalInvestedValue: Double get() = investments.sumOf { it.currentValue }
    val totalBuyValue: Double get() = investments.sumOf { it.buyValue }
    val totalProfitLoss: Double get() = totalInvestedValue - totalBuyValue
    val netWorth: Double get() = bankBalance + totalInvestedValue
    val totalBudgeted: Double get() = expenses.sumOf { it.budgeted }
    val totalActualSpend: Double get() = expenses.sumOf { it.actual }
    val availableCash: Double get() = bankBalance - totalActualSpend

    fun investmentsByType(): Map<AssetType, Double> =
        investments.groupBy { it.assetType }
            .mapValues { (_, list) -> list.sumOf { it.currentValue } }
}
