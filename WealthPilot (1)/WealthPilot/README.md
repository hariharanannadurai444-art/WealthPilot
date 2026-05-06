# 💰 WealthPilot AI — Android App

A personal wealth intelligence app built with **Kotlin + Jetpack Compose**.

---

## 📱 Screens

| Screen | Features |
|--------|----------|
| **Dashboard** | Net worth, bank balance, asset allocation %, P&L overview |
| **Investments** | Add/delete holdings (stocks, MFs, gold, bonds, crypto), grouped by type |
| **Expenses** | Track monthly commitments with budget vs actual bars |
| **AI Advice** | Personalised recommendations based on your portfolio & spending |

---

## 🚀 Setup in Android Studio

### 1. Open the project
- Launch **Android Studio** (Hedgehog or newer)
- `File → Open` → select the `WealthPilot/` folder

### 2. Sync Gradle
- Let Gradle sync automatically (it downloads all dependencies)
- If prompted, update AGP — click **Update**

### 3. Run
- Connect an Android device (API 26+) or create an emulator
- Press ▶️ **Run**

---

## 🏗️ Architecture

```
WealthPilot/
├── data/
│   ├── model/          ← Investment, Expense, FinanceState data classes
│   └── repository/     ← FinanceRepository (in-memory state, seed data)
├── viewmodel/
│   └── FinanceViewModel.kt   ← StateFlow + AI advice engine
└── ui/
    ├── theme/          ← Dark theme, color palette
    ├── Components.kt   ← Shared composables (StatCard, BudgetBar, PnLBadge…)
    ├── Navigation.kt   ← Bottom nav + NavHost
    ├── dashboard/      ← DashboardScreen.kt
    ├── investments/    ← InvestmentsScreen.kt
    ├── expenses/       ← ExpensesScreen.kt
    └── advice/         ← AdviceScreen.kt
```

Pattern: **MVVM** · UI → ViewModel → Repository (StateFlow)

---

## 🤖 AI Advice Logic

The advice engine (`FinanceViewModel.generateAdvice`) analyses:

- **Available cash** → invest surplus / warn if tight
- **Equity concentration** → rebalance if >75%
- **Gold allocation** → suggest if <10%
- **Budget overruns** → flag by category
- **Savings rate** → benchmark against 20–30% target
- **Losing positions** → flag if >10% down

All logic is local — no external API needed.

---

## 📦 Dependencies

```toml
androidx-compose-bom       = "2024.12.01"
navigation-compose         = "2.8.5"
lifecycle-viewmodel-compose = "2.8.7"
material3                  = (from BOM)
material-icons-extended    = "1.7.0"
```

---

## 🔮 Roadmap (Next Steps)

- [ ] **Room DB** — persist data across app restarts
- [ ] **Alpha Vantage / NSE API** — live stock prices
- [ ] **Charts** — MPAndroidChart / Vico for portfolio history
- [ ] **SIP Planner** — project future corpus
- [ ] **Notifications** — price alerts
- [ ] **Export PDF** — monthly report

---

## ⚠️ Disclaimer

Investment suggestions are algorithmic and for educational purposes only.  
Consult a SEBI-registered financial advisor before investing.
