package com.ivnvrmn.dolarapphometask.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal
import java.time.Instant

class Converters {

    @TypeConverter
    fun instantFromString(value: String?): Instant? = value?.let(Instant::parse)

    @TypeConverter
    fun instantToString(value: Instant?): String? = value?.toString()

    @TypeConverter
    fun bigDecimalFromString(value: String?): BigDecimal? = value?.let { BigDecimal(it) }

    @TypeConverter
    fun bigDecimalToString(value: BigDecimal?): String? = value?.toPlainString()
}