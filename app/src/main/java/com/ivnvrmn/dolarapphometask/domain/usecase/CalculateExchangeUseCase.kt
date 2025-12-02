package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.data.di.IODispatcher
import com.ivnvrmn.dolarapphometask.domain.model.ConversionDirection
import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.model.ExchangeCalculationResult
import com.ivnvrmn.dolarapphometask.domain.model.RateSide
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

class CalculateExchangeUseCase @Inject constructor(
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val currencyRepository: CurrencyRepository
) {

    suspend operator fun invoke(
        currencyCode: CurrencyCode,
        amount: BigDecimal,
        direction: ConversionDirection
    ): Result<ExchangeCalculationResult> = withContext(ioDispatcher) {
        val currency = currencyRepository.getCurrencyByCode(currencyCode)
            ?: return@withContext Result.failure(IllegalStateException("Currency not found: ${currencyCode.code}"))

        val ask = currency.lastAsk
            ?: return@withContext Result.failure(IllegalStateException("Ask not found for currency: ${currencyCode.code}"))
        val bid = currency.lastBid
            ?: return@withContext Result.failure(IllegalStateException("Bid not found for currency: ${currencyCode.code}"))


        return@withContext when (direction) {
            ConversionDirection.USDC_TO_CURRENCY -> {
                val rate = bid
                val usdcAmount = amount
                val currencyAmount = usdcAmount
                    .multiply(rate)
                    .setScale(2, RoundingMode.HALF_UP)

                Result.success(
                    ExchangeCalculationResult(
                        usdcAmount = usdcAmount,
                        currencyAmount = currencyAmount,
                        rate = rate,
                        rateSide = RateSide.BID
                    )
                )
            }

            ConversionDirection.CURRENCY_TO_USDC -> {
                val rate = ask
                val currencyAmount = amount
                val usdcAmount = currencyAmount
                    .divide(rate, 6, RoundingMode.HALF_UP)

                Result.success(
                    ExchangeCalculationResult(
                        usdcAmount = usdcAmount,
                        currencyAmount = currencyAmount,
                        rate = rate,
                        rateSide = RateSide.ASK
                    )
                )
            }
        }
    }
}