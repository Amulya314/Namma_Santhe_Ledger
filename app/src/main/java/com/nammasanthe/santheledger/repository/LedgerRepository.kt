package com.nammasanthe.santheledger.repository

import com.nammasanthe.santheledger.data.dao.CustomerDao
import com.nammasanthe.santheledger.data.dao.TransactionDao
import com.nammasanthe.santheledger.data.entity.Customer
import com.nammasanthe.santheledger.data.entity.Transaction
import com.nammasanthe.santheledger.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepository @Inject constructor(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao
) {
    // Customer operations
    fun getAllCustomers() = customerDao.getAllCustomers()
    fun searchCustomers(query: String) = customerDao.searchCustomers("%$query%")
    suspend fun getCustomerById(id: Long) = customerDao.getCustomerById(id)
    suspend fun getCustomerByName(name: String) = customerDao.getCustomerByName(name)
    suspend fun insertCustomer(customer: Customer) = customerDao.insertCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) = customerDao.deleteCustomer(customer)

    // Transaction operations
    fun getAllTransactions() = transactionDao.getAllTransactions()
    fun getTransactionsByCustomer(customerId: Long) = transactionDao.getTransactionsByCustomer(customerId)
    fun getTransactionsByType(type: TransactionType) = transactionDao.getTransactionsByType(type)
    fun getTransactionsByDate(startOfDay: Long, endOfDay: Long) = transactionDao.getTransactionsByDate(startOfDay, endOfDay)
    suspend fun insertTransaction(transaction: Transaction) = transactionDao.insertTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.deleteTransaction(transaction)

    // Summary calculations
    fun getTotalAmountByType(type: TransactionType) = transactionDao.getTotalAmountByType(type)
}
