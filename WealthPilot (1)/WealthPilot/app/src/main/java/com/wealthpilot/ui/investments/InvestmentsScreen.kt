package com.wealthpilot.ui.investments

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
import com.wealthpilot.data.model.AssetType
import com.wealthpilot.data.model.Investment
import com.wealthpilot.ui.*
import com.wealthpilot.ui.theme.*
import com.wealthpilot.viewmodel.FinanceViewModel

@Composable
fun InvestmentsScreen(vm: FinanceViewModel) {
    val state by vm.state.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PrimaryDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryGreen,
                contentColor   = PrimaryDark
            ) { Icon(Icons.Default.Add, "Add Investment") }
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
                Text("My Investments", color = TextPrimary, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold)
                Text("${state.investments.size} holdings · ${state.totalInvestedValue.toRupee()} value",
                    color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }

            // Group by asset type
            AssetType.values().forEach { type ->
                val group = state.investments.filter { it.assetType == type }
                if (group.isNotEmpty()) {
                    item {
                        Text("${type.emoji} ${type.label}", color = TextSecondary,
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp))
                    }
                    items(group, key = { it.id }) { inv ->
                        InvestmentCard(inv, onDelete = { vm.removeInvestment(inv.id) })
                    }
                }
            }

            if (state.investments.isEmpty()) {
                item { EmptyState("📈", "No investments yet. Tap + to add one.") }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddInvestmentDialog(
            onAdd = { vm.addInvestment(it); showAddDialog = false },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun InvestmentCard(inv: Investment, onDelete: () -> Unit) {
    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(inv.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Qty: ${inv.quantity} · Buy: ${inv.buyPrice.toRupee()} · CMP: ${inv.currentPrice.toRupee()}",
                        color = TextSecondary, fontSize = 11.sp)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete",
                        tint = LossRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Current: ${inv.currentValue.toRupee()}", color = TextPrimary,
                    fontWeight = FontWeight.Bold)
                PnLBadge(inv.profitLoss, inv.profitLossPct)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInvestmentDialog(onAdd: (Investment) -> Unit, onDismiss: () -> Unit) {
    var name       by remember { mutableStateOf("") }
    var qty        by remember { mutableStateOf("") }
    var buyPrice   by remember { mutableStateOf("") }
    var currentPrice by remember { mutableStateOf("") }
    var assetType  by remember { mutableStateOf(AssetType.STOCK) }
    var expanded   by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardDark,
        title = { Text("Add Investment", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Asset type picker
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = "${assetType.emoji} ${assetType.label}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Asset Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = fieldColors()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                        containerColor = SurfaceDark) {
                        AssetType.values().forEach { t ->
                            DropdownMenuItem(
                                text = { Text("${t.emoji} ${t.label}", color = TextPrimary) },
                                onClick = { assetType = t; expanded = false }
                            )
                        }
                    }
                }

                WpTextField("Investment Name", name) { name = it }
                WpTextField("Quantity", qty) { qty = it }
                WpTextField("Buy Price (₹)", buyPrice) { buyPrice = it }
                WpTextField("Current Price (₹)", currentPrice) { currentPrice = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val inv = Investment(
                    name         = name.ifBlank { "Unnamed" },
                    assetType    = assetType,
                    quantity     = qty.toDoubleOrNull() ?: 0.0,
                    buyPrice     = buyPrice.toDoubleOrNull() ?: 0.0,
                    currentPrice = currentPrice.toDoubleOrNull() ?: 0.0
                )
                onAdd(inv)
            }) { Text("Add", color = PrimaryGreen, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun WpTextField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        colors = fieldColors()
    )
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor     = TextPrimary,
    unfocusedTextColor   = TextPrimary,
    focusedBorderColor   = PrimaryGreen,
    unfocusedBorderColor = TextSecondary,
    focusedLabelColor    = PrimaryGreen,
    unfocusedLabelColor  = TextSecondary
)
