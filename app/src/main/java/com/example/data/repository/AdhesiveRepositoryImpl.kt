package com.example.data.repository

import com.example.data.local.AdhesiveDatabase
import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteEntity
import com.example.data.local.InitialDataSeeder
import com.example.data.local.PairRecommendationDao
import com.example.data.local.PairRecommendationEntity
import com.example.domain.model.MaterialType
import com.example.domain.model.RecommendationRecord
import com.example.domain.repository.AdhesiveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class AdhesiveRepositoryImpl(
    private val pairDao: PairRecommendationDao,
    private val favoriteDao: FavoriteDao
) : AdhesiveRepository {

    override fun getRecommendationFlow(
        materialA: MaterialType,
        materialB: MaterialType
    ): Flow<RecommendationRecord?> {
        return pairDao.getRecommendationFlow(materialA.id, materialB.id).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun getRecommendationDirect(
        materialA: MaterialType,
        materialB: MaterialType
    ): RecommendationRecord? {
        val entity = pairDao.getRecommendationDirect(materialA.id, materialB.id)
            ?: run {
                // In case database wasn't populated yet, seed and retry
                ensureDatabaseSeeded()
                pairDao.getRecommendationDirect(materialA.id, materialB.id)
            }
        return entity?.toDomain()
    }

    override fun getAllRecommendationsFlow(): Flow<List<RecommendationRecord>> {
        return pairDao.getAllRecommendationsFlow().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun searchRecommendations(query: String): Flow<List<RecommendationRecord>> {
        return pairDao.searchRecommendations(query).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun isFavoriteFlow(pairKey: String): Flow<Boolean> {
        return favoriteDao.isFavorite(pairKey)
    }

    override suspend fun toggleFavorite(pairKey: String) {
        val currentlyFav = favoriteDao.isFavoriteDirect(pairKey)
        if (currentlyFav) {
            favoriteDao.deleteFavorite(pairKey)
        } else {
            favoriteDao.insertFavorite(FavoriteEntity(pairKey = pairKey))
        }
    }

    override fun getFavoriteRecordsFlow(): Flow<List<RecommendationRecord>> {
        return combine(
            favoriteDao.getAllFavorites(),
            pairDao.getAllRecommendationsFlow()
        ) { favorites, allRecords ->
            val favKeys = favorites.map { it.pairKey }.toSet()
            allRecords.filter { it.pairKey in favKeys }.map { it.toDomain() }
        }
    }

    override suspend fun ensureDatabaseSeeded() {
        val expected = InitialDataSeeder.getAll36PairRecords()
            .map { PairRecommendationEntity.fromDomain(it) }
        val current = pairDao.getAllRecommendationsDirect()
        if (current.size != expected.size ||
            current.associateBy { it.pairKey } != expected.associateBy { it.pairKey }
        ) {
            // This table contains app-owned reference data; favorites are stored separately.
            // Refresh the catalog atomically when the bundled content changes.
            pairDao.replaceAll(expected)
        }
    }
}
