package com.nammasanthe.santheledger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.santheledger.data.entity.Transaction
import com.nammasanthe.santheledger.data.entity.TransactionType
import com.nammasanthe.santheledger.ui.theme.CreditGreen
import com.nammasanthe.santheledger.ui.theme.PaymentBlue
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsListScreen(
    viewModel: LedgerViewModel,
    onAddTransaction: () -> Unit
) {
    val transactions by viewModel.allTransactions.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "Credit", "Payment")

    val filteredTransactions = when (selectedTab) {
        1 -> transactions.filter { it.type == TransactionType.CREDIT }
        2 -> transactions.filter { it.type == TransactionType.PAYMENT }
        else -> transactions
    }

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(title = { Text("Transactions") })
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(filteredTransactions) { transaction ->
                TransactionItem(transaction)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
fun TransactionItem(transaction: Transaction) {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = sdf.format(Date(transaction.timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            // In a real app, we'd fetch the customer name here or include it in the transaction model/query
            Text(text = "Transaction ID: ${transaction.id}", fontWeight = FontWeight.Bold)
            Text(text = dateString, fontSize = 12.sp, color = Color.Gray)
            if (transaction.note.isNotEmpty()) {
                Text(text = transaction.note, fontSize = 14.sp)
            }
        }
        Text(
            text = "${if (transaction.type == TransactionType.CREDIT) "+" else "-"} ₹${transaction.amount}",
            color = if (transaction.type == TransactionType.CREDIT) CreditGreen else PaymentBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}
