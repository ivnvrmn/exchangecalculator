package com.ivnvrmn.dolarapphometask.data.mapper

import com.ivnvrmn.dolarapphometask.data.remote.dto.TickerDto
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField

private val tickerDateFormatter = DateTimeFormatterBuilder()
    .append(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
    .toFormatter()
    .withZone(ZoneOffset.UTC)

fun String.toInstantSafe(): Instant =
    Instant.from(tickerDateFormatter.parse(this))

fun TickerDto.toDomain(): Ticker {
    return Ticker(
        ask = ask,
        bid = bid,
        book = book,
        date = date.toInstantSafe()
    )
}