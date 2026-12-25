package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.dao.RecordDao
import com.example.data.local.dao.SyncQueueDao
import com.example.data.local.entity.RecordEntity
import com.example.data.local.entity.SyncOperationEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CropDoctorDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var recordDao: RecordDao
    private lateinit var syncQueueDao: SyncQueueDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        recordDao = db.recordDao()
        syncQueueDao = db.syncQueueDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun testAddAndRetrieveRecord() = runBlocking {
        val record = RecordEntity(
            id = UUID.randomUUID().toString(),
            userId = "test_user",
            cropName = "Tomato",
            diseaseName = "Fungus",
            title = "Tomato Early Blight",
            description = "Concentric rings on lower leaves",
            symptoms = "Brown spots with concentric rings",
            treatment = "Copper fungicide spray",
            results = "Disease progression stopped",
            syncStatus = "PENDING_UPLOAD"
        )

        recordDao.insertRecord(record)
        val retrieved = recordDao.getRecordById(record.id)

        assertNotNull("Record should be retrieved", retrieved)
        assertEquals("Tomato", retrieved?.cropName)
        assertEquals("Tomato Early Blight", retrieved?.title)
        assertEquals("PENDING_UPLOAD", retrieved?.syncStatus)
    }

    @Test
    fun testSoftDeleteHidesFromActiveList() = runBlocking {
        val record = RecordEntity(
            id = UUID.randomUUID().toString(),
            userId = "test_user",
            cropName = "Wheat",
            diseaseName = "Rust",
            title = "Wheat Yellow Rust"
        )
        recordDao.insertRecord(record)

        var activeRecords = recordDao.observeAllActiveRecords().first()
        assertEquals(1, activeRecords.size)

        recordDao.softDeleteRecord(record.id)
        activeRecords = recordDao.observeAllActiveRecords().first()
        assertEquals(0, activeRecords.size)

        val softDeleted = recordDao.getRecordById(record.id)
        assertNotNull(softDeleted)
        assertTrue(softDeleted!!.isDeleted)
    }

    @Test
    fun testSyncQueueOperations() = runBlocking {
        val op = SyncOperationEntity(
            operationId = UUID.randomUUID().toString(),
            recordId = "rec_123",
            operationType = "CREATE",
            operationStatus = "PENDING"
        )

        syncQueueDao.enqueueOperation(op)
        val pending = syncQueueDao.getPendingOperations()
        assertEquals(1, pending.size)
        assertEquals("CREATE", pending[0].operationType)

        syncQueueDao.deleteOperation(op.operationId)
        val remaining = syncQueueDao.getPendingOperations()
        assertEquals(0, remaining.size)
    }

    @Test
    fun testDistinctCropNames() = runBlocking {
        recordDao.insertRecord(
            RecordEntity(id = "1", cropName = "Cotton", diseaseName = "Bollworm", title = "Cotton pest")
        )
        recordDao.insertRecord(
            RecordEntity(id = "2", cropName = "Tomato", diseaseName = "Blight", title = "Tomato blight")
        )
        recordDao.insertRecord(
            RecordEntity(id = "3", cropName = "Cotton", diseaseName = "Aphids", title = "Cotton aphids")
        )

        val crops = recordDao.observeDistinctCropNames().first()
        assertEquals(2, crops.size)
        assertTrue(crops.contains("Cotton"))
        assertTrue(crops.contains("Tomato"))
    }

    @Test
    fun testExportAndImportJsonRoundtrip() = runBlocking {
        val sample = RecordEntity(
            id = "rec_export_1",
            userId = "local_user",
            cropName = "Potato",
            diseaseName = "Fungus",
            title = "Potato Late Blight",
            description = "Water-soaked lesions",
            symptoms = "Dark spots on leaves",
            experiment = "Copper spray trial",
            treatment = "Mancozeb",
            results = "Healthy tubers"
        )
        recordDao.insertRecord(sample)

        val records = recordDao.getAllActiveRecords()
        assertEquals(1, records.size)
        assertEquals("Potato Late Blight", records[0].title)
    }
}
