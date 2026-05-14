package com.nammasanthe.santheledger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.santheledger.ui.components.SummaryCard
import com.nammasanthe.santheledger.ui.theme.CreditGreen
import com.nammasanthe.santheledger.ui.theme.PaymentBlue
import com.nammasanthe.santheledger.ui.theme.PendingRed
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailySummaryScreen(
    viewModel: LedgerViewModel,
    onBack: () -> Unit
) {
    val totalSales by viewModel.totalSales.collectAsState()
    val totalReceived by viewModel.totalReceived.collectAsState()
    val pendingDues by viewModel.pendingDues.collectAsState()
    val aiSummary by viewModel.aiSummary.collectAsState()
    val isGenerating by viewModel.isGeneratingSummary.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.generateDailySummary(totalSales, totalReceived, pendingDues)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share Logic */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Financial Snapshot", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            
            SummaryCard(title = "Total Sales", amount = totalSales, backgroundColor = CreditGreen)
            SummaryCard(title = "Total Received", amount = totalReceived, backgroundColor = PaymentBlue)
            SummaryCard(title = "Total Pending", amount = pendingDues, backgroundColor = PendingRed)

            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "AI Insights", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Text(text = aiSummary ?: "Generating your summary...", fontSize = 16.sp)
                    }
                }
            }
            
            Button(
                onClick = { /* Share logic */ },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Summary")
            }
        }
    }
}
