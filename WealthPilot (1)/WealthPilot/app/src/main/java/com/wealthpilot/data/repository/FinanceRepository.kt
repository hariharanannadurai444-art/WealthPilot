package com.wealthpilot.data.repository

import com.wealthpilot.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object FinanceRepository {

    private val _state = MutableStateFlow(seedState())
    val state: StateFlow<FinanceState> = _state.asStateFlow()

    // ── Bank / Income ─────────────────────────────────────────────────────────

    fun updateBankBalance(amount: Double) =
        _state.update { it.copy(bankBalance = amount) }

    fun updateMonthlyIncome(amount: Double) =
        _state.update { it.copy(monthlyIncome = amount) }

    // ── Investments ───────────────────────────────────────────────────────────

    fun addInvestment(inv: Investment) =
        _state.update { it.copy(investments = it.investments + inv) }

    fun removeInvestment(id: Long) =
        _state.update { it.copy(investments = it.investments.filter { i -> i.id != id }) }

    fun updateInvestment(updated: Investment) =
        _state.update {
            it.copy(investments = it.investments.map { i ->
                if (i.id == updated.id) updated else i
            })
        }

    // ── Expenses ──────────────────────────────────────────────────────────────

    fun addExpense(exp: Expense) =
        _state.update { it.copy(expenses = it.expenses + exp) }

    fun removeExpense(id: Long) =
        _state.update { it.copy(expenses = it.expenses.filter { e -> e.id != id }) }

    fun updateExpense(updated: Expense) =
        _state.update {
            it.copy(expenses = it.expenses.map { e ->
                if (e.id == updated.id) updated else e
            })
        }

    // ── Seed data (realistic demo) ────────────────────────────────────────────

    private fun seedState() = FinanceState(
        bankBalance = 125000.0,
        monthlyIncome = 85000.0,
        investments = listOf(
            Investment(1L, "Reliance Industries", AssetType.STOCK, 10.0, 2400.0, 2710.0),
            Investment(2L, "Infosys", AssetType.STOCK, 15.0, 1500.0, 1620.0),
            Investment(3L, "Axis Bluechip Fund", AssetType.MUTUAL_FUND, 500.0, 45.0, 52.3),
            Investment(4L, "Mirae Asset ELSS", AssetType.MUTUAL_FUND, 300.0, 38.0, 44.1),
            Investment(5L, "Digital Gold", AssetType.GOLD, 5.0, 5800.0, 7250.0),
            Investment(6L, "Govt Bond 2028", AssetType.BOND, 1.0, 10000.0, 10450.0)
        ),
        expenses = listOf(
            Expense(1L, "Apartment Rent", ExpenseCategory.RENT, 18000.0, 18000.0),
            Expense(2L, "Car EMI", ExpenseCategory.EMI, 9500.0, 9500.0),
            Expense(3L, "Electricity & Internet", ExpenseCategory.UTILITIES, 2500.0, 2840.0),
            Expense(4L, "Groceries & Food", ExpenseCategory.GROCERIES, 8000.0, 7200.0),
            Expense(5L, "Petrol & Cab", ExpenseCategory.TRANSPORT, 3000.0, 3550.0),
            Expense(6L, "LIC Premium", ExpenseCategory.INSURANCE, 2000.0, 2000.0),
            Expense(7L, "OTT & Dining", ExpenseCategory.ENTERTAINMENT, 1500.0, 2100.0)
        )
    )
}
