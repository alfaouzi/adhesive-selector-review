package com.example.domain.repository

import com.example.domain.model.MaterialType
import com.example.domain.model.RecommendationRecord
import kotlinx.coroutines.flow.Flow

interface AdhesiveRepository {
    fun getRecommendationFlow(materialA: MaterialType, materialB: MaterialType): Flow<RecommendationRecord?>
    suspend fun getRecommendationDirect(materialA: MaterialType, materialB: MaterialType): RecommendationRecord?
    fun getAllRecommendationsFlow(): Flow<List<RecommendationRecord>>
    fun searchRecommendations(query: String): Flow<List<RecommendationRecord>>
    fun isFavoriteFlow(pairKey: String): Flow<Boolean>
    suspend fun toggleFavorite(pairKey: String)
    fun getFavoriteRecordsFlow(): Flow<List<RecommendationRecord>>
    suspend fun ensureDatabaseSeeded()
}
