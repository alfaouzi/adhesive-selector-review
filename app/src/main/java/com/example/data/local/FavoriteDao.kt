package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite_pairs ORDER BY created_at DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_pairs WHERE pair_key = :pairKey)")
    fun isFavorite(pairKey: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_pairs WHERE pair_key = :pairKey)")
    suspend fun isFavoriteDirect(pairKey: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorite_pairs WHERE pair_key = :pairKey")
    suspend fun deleteFavorite(pairKey: String)
}
