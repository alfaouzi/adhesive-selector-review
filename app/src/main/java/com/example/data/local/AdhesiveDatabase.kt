package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PairRecommendationEntity::class,
        FavoriteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AdhesiveDatabase : RoomDatabase() {

    abstract fun pairRecommendationDao(): PairRecommendationDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pair_recommendations ADD COLUMN suggested_family_id TEXT")
                db.execSQL("ALTER TABLE pair_recommendations ADD COLUMN alternative_family_id TEXT")
                // Backfill stable guide links for existing seeded rows; preserve all user favorites.
                db.execSQL("UPDATE pair_recommendations SET suggested_family_id = 'PVA' WHERE pair_key = 'WOOD_WOOD'")
                db.execSQL("UPDATE pair_recommendations SET suggested_family_id = 'EPOXY' WHERE pair_key = 'METAL_WOOD'")
                db.execSQL("UPDATE pair_recommendations SET suggested_family_id = 'TEXTILE_ADHESIVE' WHERE pair_key = 'FABRIC_WOOD'")
            }
        }

        @Volatile
        private var INSTANCE: AdhesiveDatabase? = null

        fun getInstance(context: Context): AdhesiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AdhesiveDatabase::class.java,
                    "the_right_adhesive.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate database on first creation in background
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(getInstance(context))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialData(database: AdhesiveDatabase) {
            val dao = database.pairRecommendationDao()
            if (dao.getCount() == 0) {
                val records = InitialDataSeeder.getAll36PairRecords()
                val entities = records.map { PairRecommendationEntity.fromDomain(it) }
                dao.insertAll(entities)
            }
        }
    }
}
