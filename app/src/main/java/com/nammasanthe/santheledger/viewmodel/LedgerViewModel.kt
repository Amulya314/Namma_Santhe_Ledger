package com.nammasanthe.santheledger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.nammasanthe.santheledger.data.entity.Customer
import com.nammasanthe.santheledger.data.entity.Transaction
import com.nammasanthe.santheledger.data.entity.TransactionType
import com.nammasanthe.santheledger.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val repository: LedgerRepository
) : ViewModel() {

    // Customer related
    val allCustomers = repository.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredCustomers = searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) repository.getAllCustomers()
            else repository.searchCustomers(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Transaction related
    val allTransactions = repository.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Summary calculations
    val totalSales = repository.getTotalAmountByType(TransactionType.CREDIT)
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalReceived = repository.getTotalAmountByType(TransactionType.PAYMENT)
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val pendingDues = combine(totalSales, totalReceived) { sales, received ->
        sales - received
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // AI Summary
    private val _aiSummary = MutableStateFlow<String?>(null)
    val aiSummary = _aiSummary.asStateFlow()

    private val _isGeneratingSummary = MutableStateFlow(false)
    val isGeneratingSummary = _isGeneratingSummary.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addCustomer(name: String, phone: String) {
        viewModelScope.launch {
            repository.insertCustomer(Customer(name = name, phone = phone))
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun addTransaction(customerId: Long, amount: Double, type: TransactionType, note: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    note = note
                )
            )
        }
    }

    fun saveTransactionWithCustomer(customerName: String, phone: String, customerId: Long, amount: Double, type: TransactionType, note: String) {
        viewModelScope.launch {
            val finalCustomerId = if (customerId == -1L) {
                // Check if customer with this name already exists (case-insensitive)
                val existing = allCustomers.value.find { it.name.equals(customerName, ignoreCase = true) }
                if (existing != null) {
                    // Update phone if it was empty
                    if (existing.phone.isEmpty() && phone.isNotEmpty()) {
                        repository.insertCustomer(existing.copy(phone = phone))
                    }
                    existing.id
                } else {
                    repository.insertCustomer(Customer(name = customerName, phone = phone))
                }
            } else {
                // Check if we should update phone for existing customer
                val existing = allCustomers.value.find { it.id == customerId }
                if (existing != null && existing.phone.isEmpty() && phone.isNotEmpty()) {
                    repository.insertCustomer(existing.copy(phone = phone))
                }
                customerId
            }

            repository.insertTransaction(
                Transaction(
                    customerId = finalCustomerId,
                    amount = amount,
                    type = type,
                    note = note
                )
            )
        }
    }

    fun generateDailySummary(sales: Double, received: Double, pending: Double) {
        viewModelScope.launch {
            _isGeneratingSummary.value = true
            try {
                val prompt = "You are a helpful business assistant for a small rural vendor. " +
                        "Today's financial summary: Total Sales: ₹$sales, Total Received: ₹$received, Total Pending: ₹$pending. " +
                        "Generate a short, encouraging summary in 2-3 sentences."
                
                // Note: You need to provide your API Key here or through a secure way
                val generativeModel = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = "YOUR_GEMINI_API_KEY" // Placeholder
                )
                val response = generativeModel.generateContent(prompt)
                _aiSummary.value = response.text
            } catch (e: Exception) {
                _aiSummary.value = "Unable to generate summary at the moment. You made ₹$sales sales, ₹$received received, and ₹$pending is pending."
            } finally {
                _isGeneratingSummary.value = false
            }
        }
    }
}
