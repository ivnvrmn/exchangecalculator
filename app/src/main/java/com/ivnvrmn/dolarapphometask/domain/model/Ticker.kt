package com.ivnvrmn.dolarapphometask.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Ticker(
    val book: String,
    val ask: BigDecimal,
    val bid: BigDecimal,
    val date: Instant
)