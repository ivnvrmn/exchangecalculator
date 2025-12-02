package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.domain.model.Currency
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAllCurrenciesUseCase @Inject constructor(
    private val repository: CurrencyRepository,
) {
    operator fun invoke(): Flow<List<Currency>> = repository.observeAllCurrencies()
}