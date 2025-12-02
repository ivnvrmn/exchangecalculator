package com.ivnvrmn.dolarapphometask.data.repository

import com.ivnvrmn.dolarapphometask.data.mapper.toDomain
import com.ivnvrmn.dolarapphometask.data.remote.ExchangeRateApi
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.Ticker
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import com.ivnvrmn.dolarapphometask.data.remote.dto.TickerDto

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeRateRepositoryImplTest {

    private lateinit var api: ExchangeRateApi
    private lateinit var repo: ExchangeRateRepositoryImpl

    @Before
    fun setUp() {
        api = mockk(relaxed = true)
        repo = ExchangeRateRepositoryImpl(api)
    }

    @Test
    fun `fetchTickersForCurrencies returns empty list and does not call api when codes list is empty`() = runTest {
        // when
        val result = repo.fetchTickersForCurrencies(emptyList())

        // then
        assertEquals(emptyList<Ticker>(), result)
        coVerify(exactly = 0) { api.getTickers(any()) }
        confirmVerified(api)
    }

    @Test
    fun `fetchTickersForCurrencies calls api with codes and maps dto to domain`() = runTest {
        // given
        val codes = listOf(
            CurrencyCode("MXN"),
            CurrencyCode("ARS")
        )

        val dto1 = mockk<TickerDto>()
        val dto2 = mockk<TickerDto>()

        mockkStatic("com.ivnvrmn.dolarapphometask.data.mapper.TickerMapperKt")

        val domain1 = mockk<Ticker>()
        val domain2 = mockk<Ticker>()

        every { dto1.toDomain() } returns domain1
        every { dto2.toDomain() } returns domain2

        coEvery { api.getTickers(listOf("MXN", "ARS")) } returns listOf(dto1, dto2)

        // when
        val result = repo.fetchTickersForCurrencies(codes)

        // then
        coVerify(exactly = 1) { api.getTickers(listOf("MXN", "ARS")) }
        assertEquals(listOf(domain1, domain2), result)

        confirmVerified(api)
    }
}