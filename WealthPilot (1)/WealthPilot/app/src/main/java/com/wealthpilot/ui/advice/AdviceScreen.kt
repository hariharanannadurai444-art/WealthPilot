package com.wealthpilot.ui.advice

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpilot.ui.toRupee
import com.wealthpilot.ui.theme.*
import com.wealthpilot.viewmodel.AdviceCard
import com.wealthpilot.viewmodel.AdviceType
import com.wealthpilot.viewmodel.FinanceViewModel

@Composable
fun AdviceScreen(vm: FinanceViewModel) {
    val state  by vm.state.collectAsState()
    val advice = remember(state) { vm.generateAdvice(state) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryDark)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("AI Advisor", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Personalised insights based on your portfolio", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
        }

        // ── Snapshot card ─────────────────────────────────────────────────────
        item { SnapshotCard(vm) }

        item {
            Text("💡 Recommendations", color = TextPrimary, fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }

        items(advice) { card -> AdviceItemCard(card) }

        item {
            Spacer(Modifier.height(16.dp))
            DisclaimerCard()
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SnapshotCard(vm: FinanceViewModel) {
    val state by vm.state.collectAsState()
    val savingsRate = if (state.monthlyIncome > 0)
        (state.availableCash / state.monthlyIncome * 100).toInt() else 0

    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("📊 Financial Snapshot", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Divider(color = SurfaceDark)

            SnapshotRow("Net Worth", state.netWorth.toRupee())
            SnapshotRow("Available Cash", state.availableCash.toRupee(),
                if (state.availableCash >= 0) ProfitGreen else LossRed)
            SnapshotRow("Savings Rate", "$savingsRate%",
                when {
                    savingsRate >= 30 -> ProfitGreen
                    savingsRate >= 15 -> GoldYellow
                    else              -> LossRed
                })
            SnapshotRow("Portfolio P&L",
                "${if (state.totalProfitLoss >= 0) "+" else ""}${state.totalProfitLoss.toRupee()}",
                if (state.totalProfitLoss >= 0) ProfitGreen else LossRed)
            SnapshotRow("Holdings", "${state.investments.size} assets")
        }
    }
}

@Composable
private fun SnapshotRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun AdviceItemCard(card: AdviceCard) {
    val (bg, border, icon) = when (card.type) {
        AdviceType.OPPORTUNITY -> Triple(
            Color(0xFF003D20), PrimaryGreen, "🟢"
        )
        AdviceType.WARNING     -> Triple(
            Color(0xFF3D0000), LossRed, "🔴"
        )
        AdviceType.REBALANCE   -> Triple(
            Color(0xFF1A1A3D), AccentBlue, "🔵"
        )
        AdviceType.POSITIVE    -> Triple(
            Color(0xFF1A2A00), GoldYellow, "⭐"
        )
    }

    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = androidx.compose.foundation.BorderStroke(1.dp, border.copy(alpha = 0.4f))
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(icon, fontSize = 16.sp)
                Text(card.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(card.body, color = TextSecondary, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun DisclaimerCard() {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .padding(12.dp)
    ) {
        Text(
            "⚠️ These are algorithmic suggestions for educational purposes only. " +
            "Always consult a SEBI-registered financial advisor before making investment decisions.",
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}
