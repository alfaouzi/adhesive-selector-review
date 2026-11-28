package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PairRecommendationEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AdhesiveDatabase : RoomDatabase() {

    abstract fun pairRecommendationDao(): PairRecommendationDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: AdhesiveDatabase? = null

        fun getInstance(context: Context): AdhesiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AdhesiveDatabase::class.java,
                    "the_right_adhesive.db"
                )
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
