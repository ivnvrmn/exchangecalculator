package com.ivnvrmn.dolarapphometask.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class TickerDto(
    @SerializedName("ask")
    val ask: BigDecimal,
    @SerializedName("bid")
    val bid: BigDecimal,
    @SerializedName("book")
    val book: String,
    @SerializedName("date")
    val date: String,
)