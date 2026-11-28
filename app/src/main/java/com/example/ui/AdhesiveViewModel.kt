package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdhesiveDatabase
import com.example.data.local.InitialDataSeeder
import com.example.data.repository.AdhesiveRepositoryImpl
import com.example.domain.model.EvaluatedRecommendation
import com.example.domain.model.MaterialType
import com.example.domain.model.PlasticSubtype
import com.example.domain.model.RecommendationRecord
import com.example.domain.model.RubberSubtype
import com.example.domain.repository.AdhesiveRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdhesiveUiState(
    val materialA: MaterialType = MaterialType.WOOD,
    val materialB: MaterialType = MaterialType.WOOD,
    val plasticSubtype: PlasticSubtype = PlasticSubtype.UNKNOWN,
    val rubberSubtype: RubberSubtype = RubberSubtype.UNKNOWN,
    val currentEvaluated: EvaluatedRecommendation? = null,
    val isFavorite: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<RecommendationRecord> = emptyList(),
    val favoriteRecords: List<RecommendationRecord> = emptyList(),
    val allRecords: List<RecommendationRecord> = emptyList(),
    val isLoading: Boolean = false
)

class AdhesiveViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: AdhesiveRepository = AdhesiveRepositoryImpl(
        AdhesiveDatabase.getInstance(application).pairRecommendationDao(),
        AdhesiveDatabase.getInstance(application).favoriteDao()
    )
) : AndroidViewModel(application) {

    private val _materialA = MutableStateFlow(MaterialType.WOOD)
    val materialA = _materialA.asStateFlow()

    private val _materialB = MutableStateFlow(MaterialType.WOOD)
    val materialB = _materialB.asStateFlow()

    private val _plasticSubtype = MutableStateFlow(PlasticSubtype.UNKNOWN)
    val plasticSubtype = _plasticSubtype.asStateFlow()

    private val _rubberSubtype = MutableStateFlow(RubberSubtype.UNKNOWN)
    val rubberSubtype = _rubberSubtype.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    init {
        // Ensure initial database population
        viewModelScope.launch {
            repository.ensureDatabaseSeeded()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentRecommendation: StateFlow<EvaluatedRecommendation?> = combine(
        _materialA,
        _materialB,
        _plasticSubtype,
        _rubberSubtype
    ) { matA, matB, plasticSub, rubberSub ->
        FourTuple(matA, matB, plasticSub, rubberSub)
    }.flatMapLatest { tuple ->
        repository.getRecommendationFlow(tuple.a, tuple.b).combine(
            _plasticSubtype.combine(_rubberSubtype) { p, r -> p to r }
        ) { record, (p, r) ->
            record?.evaluate(plasticSubtype = p, rubberSubtype = r)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val isFavorite: StateFlow<Boolean> = combine(_materialA, _materialB) { matA, matB ->
        InitialDataSeeder.getCanonicalKey(matA, matB)
    }.flatMapLatest { key ->
        repository.isFavoriteFlow(key)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<RecommendationRecord>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.getAllRecommendationsFlow()
        } else {
            repository.searchRecommendations(query.trim())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteRecords: StateFlow<List<RecommendationRecord>> = repository.getFavoriteRecordsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allRecords: StateFlow<List<RecommendationRecord>> = repository.getAllRecommendationsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectMaterialA(material: MaterialType) {
        updateMaterials(newA = material, newB = _materialB.value)
    }

    fun selectMaterialB(material: MaterialType) {
        updateMaterials(newA = _materialA.value, newB = material)
    }

    private fun updateMaterials(newA: MaterialType, newB: MaterialType) {
        val hadPlastic = _materialA.value == MaterialType.PLASTIC || _materialB.value == MaterialType.PLASTIC
        val hasPlastic = newA == MaterialType.PLASTIC || newB == MaterialType.PLASTIC
        val hadRubber = _materialA.value == MaterialType.RUBBER || _materialB.value == MaterialType.RUBBER
        val hasRubber = newA == MaterialType.RUBBER || newB == MaterialType.RUBBER

        if (hadPlastic && !hasPlastic) _plasticSubtype.value = PlasticSubtype.UNKNOWN
        if (hadRubber && !hasRubber) _rubberSubtype.value = RubberSubtype.UNKNOWN

        _materialA.value = newA
        _materialB.value = newB
    }

    fun swapMaterials() {
        val currentA = _materialA.value
        val currentB = _materialB.value
        _materialA.value = currentB
        _materialB.value = currentA
    }

    fun selectPlasticSubtype(subtype: PlasticSubtype) {
        _plasticSubtype.value = subtype
    }

    fun selectRubberSubtype(subtype: RubberSubtype) {
        _rubberSubtype.value = subtype
    }

    fun toggleFavorite() {
        val key = InitialDataSeeder.getCanonicalKey(_materialA.value, _materialB.value)
        viewModelScope.launch {
            repository.toggleFavorite(key)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AdhesiveViewModel::class.java)) {
                        return AdhesiveViewModel(application) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}

private data class FourTuple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
