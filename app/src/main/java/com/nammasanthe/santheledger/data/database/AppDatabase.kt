package com.nammasanthe.santheledger.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nammasanthe.santheledger.data.dao.CustomerDao
import com.nammasanthe.santheledger.data.dao.TransactionDao
import com.nammasanthe.santheledger.data.entity.Customer
import com.nammasanthe.santheledger.data.entity.Transaction
import com.nammasanthe.santheledger.data.util.Converters

@Database(entities = [Customer::class, Transaction::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
}
