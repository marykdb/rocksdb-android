package org.rocksdb

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionBatchLockTest {
    @Test
    fun batchSingleDeleteHonorsLocksInBothColumnFamilies() {
        RocksDB.loadLibrary()
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val path = File(cache, "rocksdb-batch-lock-${java.util.UUID.randomUUID()}")
        try {
            DBOptions().setCreateIfMissing(true).setCreateMissingColumnFamilies(true).use { dbOptions ->
                TransactionDBOptions().setDefaultLockTimeout(0).use { transactionOptions ->
                    ColumnFamilyOptions().use { familyOptions ->
                        val handles = mutableListOf<ColumnFamilyHandle>()
                        val descriptors = listOf(
                            ColumnFamilyDescriptor(RocksDB.DEFAULT_COLUMN_FAMILY, familyOptions),
                            ColumnFamilyDescriptor("other".encodeToByteArray(), familyOptions),
                        )
                        TransactionDB.open(dbOptions, transactionOptions, path.path, descriptors, handles).use { db ->
                            try {
                                handles.forEach { handle -> checkBatchLock(db, handle) }
                            } finally {
                                handles.forEach { it.close() }
                            }
                        }
                    }
                }
            }
        } finally {
            path.deleteRecursively()
        }
    }

    private fun checkBatchLock(db: TransactionDB, family: ColumnFamilyHandle) {
        val key = "key".encodeToByteArray()
        val value = "value".encodeToByteArray()
        val otherKey = "other".encodeToByteArray()
        db.put(family, key, value)
        WriteOptions().use { writes ->
            ReadOptions().use { reads ->
                WriteBatch().use { batch ->
                    batch.put(family, otherKey, value)
                    batch.singleDelete(family, key)
                    db.beginTransaction(writes).use { transaction ->
                        assertArrayEquals(value, transaction.getForUpdate(reads, family, key, true))
                        val conflict = assertThrows(RocksDBException::class.java) {
                            db.write(writes, batch)
                        }
                        assertEquals(Status.Code.TimedOut, conflict.status.code)
                        assertArrayEquals(value, db.get(family, key))
                        assertNull(db.get(family, otherKey))
                        transaction.rollback()
                    }
                    db.write(writes, batch)
                    assertNull(db.get(family, key))
                    assertArrayEquals(value, db.get(family, otherKey))
                }
            }
        }
    }
}
