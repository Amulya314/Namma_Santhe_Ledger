package com.nammasanthe.santheledger.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.santheledger.data.entity.TransactionType
import com.nammasanthe.santheledger.ui.components.SummaryCard
import com.nammasanthe.santheledger.ui.theme.CreditGreen
import com.nammasanthe.santheledger.ui.theme.PaymentBlue
import com.nammasanthe.santheledger.ui.theme.PendingRed
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailsScreen(
    viewModel: LedgerViewModel,
    customerId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val customers by viewModel.allCustomers.collectAsState()
    val customer = customers.find { it.id == customerId }
    val transactions by viewModel.allTransactions.collectAsState()
    val customerTransactions = transactions.filter { it.customerId == customerId }

    val totalGiven = customerTransactions.filter { it.type == TransactionType.CREDIT }.sumOf { it.amount }
    val totalReceived = customerTransactions.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
    val pending = totalGiven - totalReceived

    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: "Customer Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Customer")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                SummaryCard(title = "Total Given", amount = totalGiven, backgroundColor = CreditGreen, modifier = Modifier.weight(1f))
                SummaryCard(title = "Total Received", amount = totalReceived, backgroundColor = PaymentBlue, modifier = Modifier.weight(1f))
            }
            SummaryCard(title = "Pending Dues", amount = pending, backgroundColor = PendingRed)

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Transaction History", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(customerTransactions) { transaction ->
                    TransactionItem(transaction)
                    HorizontalDivider()
                }
            }

            Button(
                onClick = {
                    val phone = customer?.phone?.filter { it.isDigit() }
                    if (phone.isNullOrEmpty()) {
                        Toast.makeText(context, "No phone number available for this customer", Toast.LENGTH_SHORT).show()
                    } else {
                        val formattedPhone = if (phone.length == 10) "91$phone" else phone
                        val message = "Hello ${customer?.name}, this is a reminder regarding your pending due of ₹$pending at Namma Santhe. Please clear it at your earliest convenience."
                        
                        try {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                Text("Send WhatsApp Reminder")
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Customer") },
                text = { Text("Are you sure you want to delete ${customer?.name}? This will also delete all their transactions.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            customer?.let { 
                                viewModel.deleteCustomer(it)
                                onBack()
                            }
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
