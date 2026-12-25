package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.converters.Converters
import com.example.data.local.dao.RecordDao
import com.example.data.local.dao.SyncQueueDao
import com.example.data.local.entity.RecordEntity
import com.example.data.local.entity.SyncOperationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [RecordEntity::class, SyncOperationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recordDao(): RecordDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    appContext,
                    AppDatabase::class.java,
                    "crop_doctor.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(getInstance(appContext).recordDao(), appContext.packageName)
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                ensureSampleThumbnails(getInstance(appContext).recordDao(), appContext.packageName)
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private suspend fun ensureSampleThumbnails(recordDao: RecordDao, packageName: String) {
            val active = recordDao.getAllActiveRecords()
            if (active.isEmpty()) return
            val sampleCottonUri = "android.resource://$packageName/drawable/sample_cotton_bollworm"
            val samplePotatoUri = "android.resource://$packageName/drawable/sample_potato_blight"
            active.forEach { record ->
                if (record.localImagePaths.isEmpty() && record.cloudImageUrls.isEmpty()) {
                    when {
                        record.title.equals("Cotton Bollworm", ignoreCase = true) -> {
                            recordDao.updateRecord(record.copy(localImagePaths = listOf(sampleCottonUri)))
                        }
                        record.title.equals("Potato Late Blight", ignoreCase = true) -> {
                            recordDao.updateRecord(record.copy(localImagePaths = listOf(samplePotatoUri)))
                        }
                    }
                }
            }
        }

        private suspend fun populateInitialData(recordDao: RecordDao, packageName: String) {
            val now = System.currentTimeMillis()
            val sampleTomatoUri = "android.resource://$packageName/drawable/sample_tomato_blight"
            val sampleWheatUri = "android.resource://$packageName/drawable/sample_wheat_rust"
            val sampleCottonUri = "android.resource://$packageName/drawable/sample_cotton_bollworm"
            val samplePotatoUri = "android.resource://$packageName/drawable/sample_potato_blight"

            val samples = listOf(
                RecordEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "local_demo",
                    cropName = "Tomato",
                    diseaseName = "Fungus",
                    title = "Tomato Leaf Blight",
                    description = "Leaf spots and yellowing on leaves.",
                    symptoms = "Yellow spots, brown patches.",
                    experiment = "Used organic treatment.",
                    treatment = "Neem Spray + Fungicide.",
                    results = "Good results, 80% control.",
                    localImagePaths = listOf(sampleTomatoUri),
                    cloudImageUrls = emptyList(),
                    createdAt = now - (2L * 86400000L),
                    updatedAt = now - (2L * 86400000L),
                    syncStatus = "SYNCED",
                    isDeleted = false
                ),
                RecordEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "local_demo",
                    cropName = "Wheat",
                    diseaseName = "Fungus",
                    title = "Wheat Rust",
                    description = "Orange-brown powdery pustules observed on wheat flag leaves.",
                    symptoms = "Rust pustules, reduced grain fill.",
                    experiment = "Tested bio-fungicide foliar application.",
                    treatment = "Triazole fungicide combined with potassium silicate.",
                    results = "Pustule spread halted within 4 days.",
                    localImagePaths = listOf(sampleWheatUri),
                    cloudImageUrls = emptyList(),
                    createdAt = now - (3L * 86400000L),
                    updatedAt = now - (3L * 86400000L),
                    syncStatus = "SYNCED",
                    isDeleted = false
                ),
                RecordEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "local_demo",
                    cropName = "Cotton",
                    diseaseName = "Insect",
                    title = "Cotton Bollworm",
                    description = "Larvae boring into cotton squares and bolls.",
                    symptoms = "Bore holes, flared bracts, flower dropping.",
                    experiment = "Introduced pheromone traps alongside neem extract.",
                    treatment = "Integrated pest management with spinosad.",
                    results = "85% pest density reduction, intact bolls.",
                    localImagePaths = listOf(sampleCottonUri),
                    cloudImageUrls = emptyList(),
                    createdAt = now - (7L * 86400000L),
                    updatedAt = now - (7L * 86400000L),
                    syncStatus = "SYNCED",
                    isDeleted = false
                ),
                RecordEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "local_demo",
                    cropName = "Potato",
                    diseaseName = "Fungus",
                    title = "Potato Late Blight",
                    description = "Water-soaked lesions turning dark brown with white fungal mold underneath.",
                    symptoms = "Rapid foliage collapse after high humidity.",
                    experiment = "Copper fungicide preventative spray schedule.",
                    treatment = "Mancozeb + Metalaxyl alternating regimen.",
                    results = "Disease progression checked, healthy tubers.",
                    localImagePaths = listOf(samplePotatoUri),
                    cloudImageUrls = emptyList(),
                    createdAt = now - (8L * 86400000L),
                    updatedAt = now - (8L * 86400000L),
                    syncStatus = "SYNCED",
                    isDeleted = false
                )
            )
            recordDao.insertRecords(samples)
        }
    }
}
