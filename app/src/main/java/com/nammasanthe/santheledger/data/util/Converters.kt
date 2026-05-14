package com.nammasanthe.santheledger.data.util

import androidx.room.TypeConverter
import com.nammasanthe.santheledger.data.entity.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String {
        return type.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
}
