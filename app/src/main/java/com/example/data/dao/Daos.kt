package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.BillEntity
import com.example.data.entity.PaymentAllocationEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.PersonEntity
import com.example.data.entity.QuantityEntryEntity
import com.example.data.entity.SettlementSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM people WHERE isArchived = 0 ORDER BY name ASC")
    fun getAllActive(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people ORDER BY name ASC")
    fun getAll(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people ORDER BY name ASC")
    suspend fun getAllSync(): List<PersonEntity>

    @Query("SELECT * FROM people WHERE id = :id")
    fun getById(id: Long): Flow<PersonEntity?>

    @Query("SELECT * FROM people WHERE id = :id")
    suspend fun getByIdSync(id: Long): PersonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(person: PersonEntity): Long

    @Update
    suspend fun update(person: PersonEntity)

    @Delete
    suspend fun delete(person: PersonEntity)

    @Query("UPDATE people SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE personId = :personId AND dateStr LIKE :monthPrefix || '%' ORDER BY dateStr ASC")
    fun getForPersonAndMonth(personId: Long, monthPrefix: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE personId = :personId AND dateStr LIKE :monthPrefix || '%' ORDER BY dateStr ASC")
    suspend fun getForPersonAndMonthSync(personId: Long, monthPrefix: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE dateStr = :dateStr")
    fun getForDate(dateStr: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE personId = :personId AND dateStr = :dateStr")
    suspend fun getForPersonAndDate(personId: Long, dateStr: String): AttendanceEntity?

    @Query("SELECT * FROM attendance ORDER BY dateStr DESC")
    fun getAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY dateStr DESC")
    suspend fun getAllSync(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(attendance: AttendanceEntity): Long

    @Delete
    suspend fun delete(attendance: AttendanceEntity)
}

@Dao
interface QuantityEntryDao {
    @Query("SELECT * FROM quantity_entries WHERE personId = :personId AND dateStr LIKE :monthPrefix || '%' ORDER BY dateStr ASC")
    fun getForPersonAndMonth(personId: Long, monthPrefix: String): Flow<List<QuantityEntryEntity>>

    @Query("SELECT * FROM quantity_entries WHERE personId = :personId AND dateStr LIKE :monthPrefix || '%' ORDER BY dateStr ASC")
    suspend fun getForPersonAndMonthSync(personId: Long, monthPrefix: String): List<QuantityEntryEntity>

    @Query("SELECT * FROM quantity_entries WHERE dateStr = :dateStr")
    fun getForDate(dateStr: String): Flow<List<QuantityEntryEntity>>

    @Query("SELECT * FROM quantity_entries WHERE personId = :personId AND dateStr = :dateStr")
    suspend fun getForPersonAndDate(personId: Long, dateStr: String): QuantityEntryEntity?

    @Query("SELECT * FROM quantity_entries ORDER BY dateStr DESC")
    fun getAll(): Flow<List<QuantityEntryEntity>>

    @Query("SELECT * FROM quantity_entries ORDER BY dateStr DESC")
    suspend fun getAllSync(): List<QuantityEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entry: QuantityEntryEntity): Long

    @Delete
    suspend fun delete(entry: QuantityEntryEntity)
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE personId = :personId ORDER BY period DESC")
    fun getForPerson(personId: Long): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE personId = :personId AND period = :period")
    suspend fun getForPersonAndPeriod(personId: Long, period: String): BillEntity?

    @Query("SELECT * FROM bills WHERE period = :period")
    fun getForPeriod(period: String): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills ORDER BY period DESC")
    fun getAll(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills ORDER BY period DESC")
    suspend fun getAllSync(): List<BillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bill: BillEntity): Long

    @Update
    suspend fun update(bill: BillEntity)

    @Delete
    suspend fun delete(bill: BillEntity)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY dateStr DESC, id DESC")
    fun getAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY dateStr DESC, id DESC")
    suspend fun getAllSync(): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE personId = :personId ORDER BY dateStr DESC, id DESC")
    fun getForPerson(personId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE personId = :personId ORDER BY dateStr DESC, id DESC")
    suspend fun getForPersonSync(personId: Long): List<PaymentEntity>

    @Query("SELECT * FROM payments ORDER BY dateStr DESC, id DESC LIMIT :limit")
    fun getRecent(limit: Int = 20): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Delete
    suspend fun delete(payment: PaymentEntity)
}

@Dao
interface PaymentAllocationDao {
    @Query("SELECT * FROM payment_allocations WHERE billId = :billId")
    fun getAllocationsForBill(billId: Long): Flow<List<PaymentAllocationEntity>>

    @Query("SELECT * FROM payment_allocations WHERE billId = :billId")
    suspend fun getAllocationsForBillSync(billId: Long): List<PaymentAllocationEntity>

    @Query("SELECT * FROM payment_allocations WHERE paymentId = :paymentId")
    suspend fun getAllocationsForPaymentSync(paymentId: Long): List<PaymentAllocationEntity>

    @Query("SELECT * FROM payment_allocations")
    fun getAll(): Flow<List<PaymentAllocationEntity>>

    @Query("SELECT * FROM payment_allocations")
    suspend fun getAllSync(): List<PaymentAllocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(allocation: PaymentAllocationEntity): Long

    @Delete
    suspend fun delete(allocation: PaymentAllocationEntity)
}

@Dao
interface SettlementSnapshotDao {
    @Query("SELECT * FROM settlement_snapshots WHERE personId = :personId ORDER BY period DESC")
    fun getForPerson(personId: Long): Flow<List<SettlementSnapshotEntity>>

    @Query("SELECT * FROM settlement_snapshots WHERE personId = :personId AND period = :period")
    suspend fun getForPersonAndPeriod(personId: Long, period: String): SettlementSnapshotEntity?

    @Query("SELECT * FROM settlement_snapshots ORDER BY period DESC")
    fun getAll(): Flow<List<SettlementSnapshotEntity>>

    @Query("SELECT * FROM settlement_snapshots ORDER BY period DESC")
    suspend fun getAllSync(): List<SettlementSnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: SettlementSnapshotEntity): Long

    @Delete
    suspend fun delete(snapshot: SettlementSnapshotEntity)
}
