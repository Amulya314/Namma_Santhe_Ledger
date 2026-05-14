package com.nammasanthe.santheledger.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nammasanthe.santheledger.data.entity.TransactionType
import com.nammasanthe.santheledger.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: LedgerViewModel,
    transactionType: TransactionType,
    onBack: () -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    
    val customers by viewModel.allCustomers.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var selectedCustomerId by remember { mutableLongStateOf(-1L) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (transactionType == TransactionType.CREDIT) "Add Credit" else "Add Payment") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            // Customer Selection
            Column {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { 
                        customerName = it
                        expanded = true
                        val matched = customers.find { c -> c.name.equals(it, ignoreCase = true) }
                        if (matched != null) {
                            selectedCustomerId = matched.id
                            if (phoneNumber.isEmpty()) phoneNumber = matched.phone
                        } else {
                            selectedCustomerId = -1L
                        }
                    },
                    label = { Text("Customer Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                if (expanded && customerName.isNotEmpty()) {
                    val filtered = customers.filter { it.name.contains(customerName, ignoreCase = true) }
                    if (filtered.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shadowElevation = 4.dp
                        ) {
                            Column {
                                filtered.forEach { customer ->
                                    DropdownMenuItem(
                                        text = { Text(customer.name) },
                                        onClick = {
                                            customerName = customer.name
                                            phoneNumber = customer.phone
                                            selectedCustomerId = customer.id
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.all { char -> char.isDigit() }) phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amount = it },
                label = { Text("Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    if (customerName.isNotBlank() && amt != null && amt > 0) {
                        viewModel.saveTransactionWithCustomer(
                            customerName = customerName.trim(),
                            phone = phoneNumber.trim(),
                            customerId = selectedCustomerId,
                            amount = amt,
                            type = transactionType,
                            note = note.trim()
                        )
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                enabled = customerName.isNotBlank() && amount.isNotBlank()
            ) {
                Text(if (transactionType == TransactionType.CREDIT) "Save Credit" else "Save Payment")
            }
        }
    }
}
