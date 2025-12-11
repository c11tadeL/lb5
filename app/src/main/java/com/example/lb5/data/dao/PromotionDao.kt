package com.example.lb5.data.dao

import androidx.room.*
import com.example.lb5.data.model.Promotion
import kotlinx.coroutines.flow.Flow

@Dao
interface PromotionDao {

    @Query("SELECT * FROM promotions ORDER BY id ASC")
    fun getAllPromotions(): Flow<List<Promotion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromotions(promotions: List<Promotion>)

    @Delete
    suspend fun deletePromotion(promotion: Promotion)

    @Query("DELETE FROM promotions")
    suspend fun deleteAllPromotions()
}