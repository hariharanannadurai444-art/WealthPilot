package com.wealthpilot.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wealthpilot.ui.theme.*

// ── Stat card with gradient ───────────────────────────────────────────────────

@Composable
fun StatCard(
    label: String,
    value: String,
    subLabel: String = "",
    gradient: List<Color> = listOf(CardDark, SurfaceDark),
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(gradient))
            .padding(16.dp)
    ) {
        Column {
            Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text(value, color = valueColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (subLabel.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(subLabel, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

// ── Section header ────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        color = TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

// ── Amount formatter ──────────────────────────────────────────────────────────

fun Double.toRupee(): String =
    "₹%,.0f".format(this)

fun Double.toPct(): String =
    "%.1f%%".format(this)

// ── P&L chip ─────────────────────────────────────────────────────────────────

@Composable
fun PnLBadge(value: Double, pct: Double) {
    val isPos = value >= 0
    val color = if (isPos) ProfitGreen else LossRed
    val sign  = if (isPos) "▲" else "▼"
    Surface(
        color  = color.copy(alpha = 0.15f),
        shape  = RoundedCornerShape(8.dp)
    ) {
        Text(
            text     = "$sign ${value.toRupee()} (${pct.toPct()})",
            color    = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ── Progress bar ──────────────────────────────────────────────────────────────

@Composable
fun BudgetBar(budgeted: Double, actual: Double, modifier: Modifier = Modifier) {
    val fraction = (actual / budgeted.coerceAtLeast(1.0)).coerceIn(0.0, 1.0).toFloat()
    val color = when {
        fraction > 1f  -> LossRed
        fraction > 0.8f -> GoldYellow
        else            -> ProfitGreen
    }
    Column(modifier) {
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = SurfaceDark
        )
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Spent: ${actual.toRupee()}", color = TextSecondary, fontSize = 10.sp)
            Text("Budget: ${budgeted.toRupee()}", color = TextSecondary, fontSize = 10.sp)
        }
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
fun EmptyState(emoji: String, message: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(message, color = TextSecondary, fontSize = 14.sp)
        }
    }
}
