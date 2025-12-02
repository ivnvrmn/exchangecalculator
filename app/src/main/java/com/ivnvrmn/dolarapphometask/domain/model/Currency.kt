package com.ivnvrmn.dolarapphometask.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Currency(
    val code: CurrencyCode,
    val isSelected: Boolean,
    val lastAsk: BigDecimal?,
    val lastBid: BigDecimal?,
    val lastUpdated: Instant?,
)