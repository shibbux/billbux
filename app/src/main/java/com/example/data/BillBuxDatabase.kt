package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.dao.AttendanceDao
import com.example.data.dao.BillDao
import com.example.data.dao.PaymentAllocationDao
import com.example.data.dao.PaymentDao
import com.example.data.dao.PersonDao
import com.example.data.dao.QuantityEntryDao
import com.example.data.dao.SettlementSnapshotDao
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.BillEntity
import com.example.data.entity.PaymentAllocationEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.PersonEntity
import com.example.data.entity.QuantityEntryEntity
import com.example.data.entity.SettlementSnapshotEntity

@Database(
    entities = [
        PersonEntity::class,
        AttendanceEntity::class,
        QuantityEntryEntity::class,
        BillEntity::class,
        PaymentEntity::class,
        PaymentAllocationEntity::class,
        SettlementSnapshotEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BillBuxDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun quantityEntryDao(): QuantityEntryDao
    abstract fun billDao(): BillDao
    abstract fun paymentDao(): PaymentDao
    abstract fun paymentAllocationDao(): PaymentAllocationDao
    abstract fun settlementSnapshotDao(): SettlementSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: BillBuxDatabase? = null

        fun getDatabase(context: Context): BillBuxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BillBuxDatabase::class.java,
                    "billbux_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
