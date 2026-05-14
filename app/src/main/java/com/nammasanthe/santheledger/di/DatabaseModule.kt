package com.nammasanthe.santheledger.di

import android.content.Context
import androidx.room.Room
import com.nammasanthe.santheledger.data.dao.CustomerDao
import com.nammasanthe.santheledger.data.dao.TransactionDao
import com.nammasanthe.santheledger.data.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "santhe_ledger_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideCustomerDao(database: AppDatabase): CustomerDao {
        return database.customerDao()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }
}
