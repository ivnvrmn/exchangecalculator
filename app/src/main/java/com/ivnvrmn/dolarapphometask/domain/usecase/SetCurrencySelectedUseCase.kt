package com.ivnvrmn.dolarapphometask.domain.usecase

import com.ivnvrmn.dolarapphometask.domain.model.CurrencyCode
import com.ivnvrmn.dolarapphometask.domain.repository.CurrencyRepository
import javax.inject.Inject

class SetCurrencySelectedUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(code: CurrencyCode) {
        repository.updateSelectedCurrency(code)
    }
}