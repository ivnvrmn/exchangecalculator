package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.data.di.IODispatcher
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class InitializeCurrenciesUseCase @Inject constructor(
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val currencyRepository: CurrencyRepository,
) {

    suspend operator fun invoke() = withContext(ioDispatcher) {
        val selected = currencyRepository.getSelectedCurrenciesOnce()
        if (selected.isNotEmpty()) return@withContext

        currencyRepository.syncAvailableCurrencies()

        val all = currencyRepository.getAllCurrenciesOnce()
        if (all.isEmpty()) return@withContext // TODO handle broken case

        val alreadySelected = all.any { it.isSelected }
        if (!alreadySelected) {
            val first = all.first()
            currencyRepository.setCurrencySelected(first.code, true)
        }
    }
}