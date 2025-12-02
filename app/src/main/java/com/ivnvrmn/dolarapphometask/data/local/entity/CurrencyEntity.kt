package com.ivnvrmn.dolarapphometask.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant

@Entity(tableName = "currencies")
data class CurrencyEntity(
    @PrimaryKey
    val code: String,
    val isSelected: Boolean,
    val lastAsk: BigDecimal?,
    val lastBid: BigDecimal?,
    val lastUpdated: Instant?,
)