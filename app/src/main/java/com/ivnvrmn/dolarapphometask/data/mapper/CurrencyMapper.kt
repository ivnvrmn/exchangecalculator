package com.ivnvrmn.dolarapphometask.data.mapper

import com.ivnvrmn.dolarapphometask.data.local.entity.CurrencyEntity
import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode

fun CurrencyEntity.toDomain(): Currency =
    Currency(
        code = CurrencyCode(code),
        isSelected = isSelected,
        lastAsk = lastAsk,
        lastBid = lastBid,
        lastUpdated = lastUpdated
    )