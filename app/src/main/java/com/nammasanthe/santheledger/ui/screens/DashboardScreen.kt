package com.nammasanthe.santheledger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.santheledger.ui.components.GradientTopBar
import com.nammasanthe.santheledger.ui.components.QuickActionButton
import com.nammasanthe.santheledger.ui.components.SummaryCard
import com.nammasanthe.santheledger.ui.theme.CreditGreen
import com.nammasanthe.santheledger.ui.theme.PaymentBlue
import com.nammasanthe.santheledger.ui.theme.PendingRed
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel

@Composable
fun DashboardScreen(
    viewModel: LedgerViewModel,
    onAddCredit: () -> Unit,
    onAddPayment: () -> Unit,
    onViewCustomers: () -> Unit,
    onViewTransactions: () -> Unit,
    onViewSummary: () -> Unit
) {
    val totalSales by viewModel.totalSales.collectAsState()
    val totalReceived by viewModel.totalReceived.collectAsState()
    val pendingDues by viewModel.pendingDues.collectAsState()

    Scaffold(
        topBar = { GradientTopBar(title = "Welcome to Namma Santhe") },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCredit) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(
                        title = "Total Sales",
                        amount = totalSales,
                        backgroundColor = CreditGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(
                        title = "Total Received",
                        amount = totalReceived,
                        backgroundColor = PaymentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Total Pending",
                        amount = pendingDues,
                        backgroundColor = PendingRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Quick Actions", fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row {
                    QuickActionButton(text = "Add Credit", onClick = onAddCredit, modifier = Modifier.weight(1f))
                    QuickActionButton(text = "Add Payment", onClick = onAddPayment, modifier = Modifier.weight(1f))
                }
                Row {
                    QuickActionButton(text = "View Customers", onClick = onViewCustomers, modifier = Modifier.weight(1f))
                    QuickActionButton(text = "Daily Summary", onClick = onViewSummary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
