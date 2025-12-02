package com.ivnvrmn.dolarapphometask.domain.model

import java.math.BigDecimal

data class ExchangeCalculationResult(
    val usdcAmount: BigDecimal,
    val currencyAmount: BigDecimal,
    val rate: BigDecimal,
    val rateSide: RateSide,
)

enum class RateSide { ASK, BID }