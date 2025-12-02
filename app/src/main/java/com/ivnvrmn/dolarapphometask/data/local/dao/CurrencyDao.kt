package com.ivnvrmn.dolarapphometask.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ivnvrmn.dolarapphometask.data.local.entity.CurrencyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyDao {

    @Query("SELECT * FROM currencies ORDER BY code ASC")
    fun observeAllCurrencies(): Flow<List<CurrencyEntity>>

    @Query("SELECT * FROM currencies WHERE isSelected = 1 ORDER BY code ASC")
    fun observeSelectedCurrencies(): Flow<List<CurrencyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CurrencyEntity>)

    @Query("UPDATE currencies SET isSelected = :selected WHERE code = :code")
    suspend fun updateSelection(code: String, selected: Boolean)

    @Query("SELECT * FROM currencies")
    suspend fun getAllOnce(): List<CurrencyEntity>

    @Query("SELECT * FROM currencies WHERE code = :code LIMIT 1")
    suspend fun getByCode(code: String): CurrencyEntity?

    @Query("UPDATE currencies SET isSelected = 0")
    suspend fun clearSelection()

    @Query("UPDATE currencies SET isSelected = 1 WHERE code = :code")
    suspend fun markSelected(code: String)

    @Transaction
    suspend fun updateSelectedCurrency(code: String) {
        clearSelection()
        markSelected(code)
    }
}