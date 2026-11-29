package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AdhesiveDatabase
import com.example.data.local.FavoriteEntity
import com.example.data.local.InitialDataSeeder
import com.example.data.local.PairRecommendationEntity
import com.example.data.repository.AdhesiveRepositoryImpl
import com.example.domain.model.MaterialType
import com.example.domain.model.PlasticSubtype
import com.example.domain.model.RubberSubtype
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Android Room Database integration tests.
 * Runs with Robolectric to test SQLite queries, DAOs, reactive Flows, and transactions.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AdhesiveRoomDatabaseTest {

    private lateinit var database: AdhesiveDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, AdhesiveDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        runBlocking {
            val records = InitialDataSeeder.getAll36PairRecords()
            val entities = records.map { PairRecommendationEntity.fromDomain(it) }
            database.pairRecommendationDao().insertAll(entities)
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testRoomDaoStoresAll36CanonicalPairs() = runBlocking {
        val count = database.pairRecommendationDao().getCount()
        assertEquals("Room database must contain all 36 canonical pairs", 36, count)
    }

    @Test
    fun testRoomQueryExhibitsStrictSymmetry() = runBlocking {
        val dao = database.pairRecommendationDao()
        val materials = MaterialType.entries

        for (m1 in materials) {
            for (m2 in materials) {
                val forward = dao.getRecommendationDirect(m1.id, m2.id)
                val reversed = dao.getRecommendationDirect(m2.id, m1.id)

                assertNotNull("Room must find recommendation for (${m1.id}, ${m2.id})", forward)
                assertNotNull("Room must find recommendation for (${m2.id}, ${m1.id})", reversed)

                assertEquals(
                    "Room query symmetry: pair keys must match",
                    forward?.pairKey,
                    reversed?.pairKey
                )
                assertEquals(
                    "Room query symmetry: suggested adhesive must match",
                    forward?.suggestedAdhesiveAr,
                    reversed?.suggestedAdhesiveAr
                )
            }
        }
    }

    @Test
    fun testFavoriteDaoPersistenceAndFlow() = runBlocking {
        val favoriteDao = database.favoriteDao()
        val testKey = "CERAMIC_WOOD"

        // Initially not a favorite
        assertFalse("Key should not be a favorite initially", favoriteDao.isFavoriteDirect(testKey))

        // Insert favorite
        favoriteDao.insertFavorite(FavoriteEntity(pairKey = testKey))
        assertTrue("Key should be a favorite after insertion", favoriteDao.isFavoriteDirect(testKey))

        val favoritesList = favoriteDao.getAllFavorites().first()
        assertEquals("Favorites list size should be 1", 1, favoritesList.size)
        assertEquals("Favorite key should match", testKey, favoritesList[0].pairKey)

        // Delete favorite
        favoriteDao.deleteFavorite(testKey)
        assertFalse("Key should not be a favorite after deletion", favoriteDao.isFavoriteDirect(testKey))
    }


    @Test
    fun testEnsureDatabaseSeededRefreshesCatalogWithoutLosingFavorites() = runBlocking {
        val pairDao = database.pairRecommendationDao()
        val favoriteDao = database.favoriteDao()
        val key = "WOOD_WOOD"
        favoriteDao.insertFavorite(FavoriteEntity(pairKey = key))

        val oldRecord = pairDao.getByKey(key)!!
        pairDao.insert(oldRecord.copy(suggestedAdhesiveAr = "نص قديم"))

        AdhesiveRepositoryImpl(pairDao, favoriteDao).ensureDatabaseSeeded()

        val refreshed = pairDao.getByKey(key)!!
        val expected = InitialDataSeeder.getAll36PairRecords().first { it.pairKey == key }
        assertEquals(expected.suggestedAdhesiveAr, refreshed.suggestedAdhesiveAr)
        assertTrue("Catalog refresh must preserve the separate favorites table", favoriteDao.isFavoriteDirect(key))
        assertEquals(36, pairDao.getCount())
    }

    @Test
    fun testChangingAwayFromPlasticOrRubberResetsItsSubtype() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = com.example.ui.AdhesiveViewModel(app)

        viewModel.selectMaterialA(MaterialType.PLASTIC)
        viewModel.selectPlasticSubtype(PlasticSubtype.PE_PP)
        viewModel.selectMaterialA(MaterialType.METAL)
        assertEquals(PlasticSubtype.UNKNOWN, viewModel.plasticSubtype.value)

        viewModel.selectMaterialB(MaterialType.RUBBER)
        viewModel.selectRubberSubtype(RubberSubtype.SILICONE)
        viewModel.selectMaterialB(MaterialType.WOOD)
        assertEquals(RubberSubtype.UNKNOWN, viewModel.rubberSubtype.value)
    }

    @Test
    fun testAdhesiveViewModelInstantiation() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        // 1. Verify default AndroidViewModelFactory
        val androidFactory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        val vmFromAndroidFactory = androidFactory.create(com.example.ui.AdhesiveViewModel::class.java)
        assertNotNull("AdhesiveViewModel must be successfully instantiated by AndroidViewModelFactory", vmFromAndroidFactory)

        // 2. Verify explicit AdhesiveViewModel.Factory used by MainActivity
        val customFactory = com.example.ui.AdhesiveViewModel.Factory(app)
        val vmFromCustomFactory = customFactory.create(com.example.ui.AdhesiveViewModel::class.java)
        assertNotNull("AdhesiveViewModel must be successfully instantiated by AdhesiveViewModel.Factory", vmFromCustomFactory)
    }
}
