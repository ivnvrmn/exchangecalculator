package com.ivnvrmn.dolarapphometask.data.mapper

import com.ivnvrmn.dolarapphometask.data.remote.dto.TickerDto
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.ZoneOffset

class TickerMapperTest {

    @Test
    fun `toInstantSafe parses timestamp with nanoseconds`() {
        // given
        val text = "2025-11-30T15:28:25.148199010"

        // when
        val instant = text.toInstantSafe()

        // then: expected = same local date-time interpreted as UTC
        val expected = LocalDateTime.parse("2025-11-30T15:28:25.148199010")
            .toInstant(ZoneOffset.UTC)

        assertEquals(expected, instant)
    }

    @Test
    fun `toInstantSafe parses timestamp without fractional seconds`() {
        // given
        val text = "2025-11-30T15:28:25"

        // when
        val instant = text.toInstantSafe()

        // then
        val expected = LocalDateTime.parse("2025-11-30T15:28:25")
            .toInstant(ZoneOffset.UTC)

        assertEquals(expected, instant)
    }

    @Test
    fun `toDomain maps all fields correctly`() {
        // given
        val ask = BigDecimal("18.4105000000")
        val bid = BigDecimal("18.4069700000")
        val book = "usdc_mxn"
        val dateText = "2025-10-21T09:44:18.512194175"

        val dto = TickerDto(
            ask = ask,
            bid = bid,
            book = book,
            date = dateText
        )

        // when
        val domain: Ticker = dto.toDomain()

        // then
        // scalar fields are copied
        assertEquals(ask, domain.ask)
        assertEquals(bid, domain.bid)
        assertEquals(book, domain.book)

        // date is parsed using toInstantSafe()
        val expectedInstant = dateText.toInstantSafe()
        assertEquals(expectedInstant, domain.date)
    }
}