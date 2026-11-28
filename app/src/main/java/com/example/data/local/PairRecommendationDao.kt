package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PairRecommendationDao {

    @Query("""
        SELECT * FROM pair_recommendations 
        WHERE (material_a_id = :matA AND material_b_id = :matB)
           OR (material_a_id = :matB AND material_b_id = :matA)
        LIMIT 1
    """)
    fun getRecommendationFlow(matA: String, matB: String): Flow<PairRecommendationEntity?>

    @Query("""
        SELECT * FROM pair_recommendations 
        WHERE (material_a_id = :matA AND material_b_id = :matB)
           OR (material_a_id = :matB AND material_b_id = :matA)
        LIMIT 1
    """)
    suspend fun getRecommendationDirect(matA: String, matB: String): PairRecommendationEntity?

    @Query("SELECT * FROM pair_recommendations WHERE pair_key = :pairKey LIMIT 1")
    suspend fun getByKey(pairKey: String): PairRecommendationEntity?

    @Query("SELECT * FROM pair_recommendations ORDER BY pair_key ASC")
    fun getAllRecommendationsFlow(): Flow<List<PairRecommendationEntity>>

    @Query("SELECT * FROM pair_recommendations ORDER BY pair_key ASC")
    suspend fun getAllRecommendationsDirect(): List<PairRecommendationEntity>

    @Query("SELECT COUNT(*) FROM pair_recommendations")
    suspend fun getCount(): Int

    @Query("""
        SELECT * FROM pair_recommendations 
        WHERE suggested_adhesive_ar LIKE '%' || :query || '%'
           OR suggested_adhesive_en LIKE '%' || :query || '%'
           OR alternative_adhesive_ar LIKE '%' || :query || '%'
           OR explanation_ar LIKE '%' || :query || '%'
           OR conditions_limitations_ar LIKE '%' || :query || '%'
           OR material_a_id LIKE '%' || :query || '%'
           OR material_b_id LIKE '%' || :query || '%'
        ORDER BY is_verified DESC, pair_key ASC
    """)
    fun searchRecommendations(query: String): Flow<List<PairRecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PairRecommendationEntity>)

    @Query("DELETE FROM pair_recommendations")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(entities: List<PairRecommendationEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PairRecommendationEntity)
}
