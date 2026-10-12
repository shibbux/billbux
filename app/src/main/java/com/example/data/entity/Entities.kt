package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.AttendanceStatus
import com.example.data.model.BillStatus
import com.example.data.model.BillingType
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.data.model.ServiceType

@Entity(tableName = "people")
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String? = null,
    val serviceType: ServiceType,
    val billingType: BillingType,
    val baseRatePaise: Long,
    val unit: String = "month",
    val paidLeavesAllowedPerMonth: Int = 0,
    val isDailyPaidLeaveEligible: Boolean = false,
    val startDate: String, // YYYY-MM-DD
    val paymentDueDayOfMonth: Int = 1, // 1 to 31: day of month when payment is due
    val notes: String? = null,
    val isArchived: Boolean = false
)

@Entity(
    tableName = "attendance",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId", "dateStr"], unique = true)
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val dateStr: String, // YYYY-MM-DD
    val status: AttendanceStatus,
    val note: String? = null
)

@Entity(
    tableName = "quantity_entries",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId", "dateStr"])
    ]
)
data class QuantityEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val dateStr: String, // YYYY-MM-DD
    val qtyMilli: Long, // decimal quantity * 1000
    val ratePaise: Long, // snapshot rate in paise per unit
    val amountPaise: Long, // (qtyMilli * ratePaise + 500) / 1000
    val isSkipped: Boolean = false,
    val note: String? = null
)

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId", "period"], unique = true)
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val period: String, // YYYY-MM
    val grossPaise: Long,
    val baseAmountPaise: Long,
    val deductionsPaise: Long = 0,
    val additionsPaise: Long = 0,
    val status: BillStatus = BillStatus.UNPAID,
    val note: String? = null
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId"]),
        Index(value = ["dateStr"])
    ]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val dateStr: String, // YYYY-MM-DD
    val amountPaise: Long,
    val type: PaymentType,
    val method: PaymentMethod,
    val note: String? = null,
    val appliedMonth: String? = null // optional YYYY-MM
)

@Entity(
    tableName = "payment_allocations",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["paymentId"]),
        Index(value = ["billId"])
    ]
)
data class PaymentAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val paymentId: Long,
    val billId: Long,
    val allocatedPaise: Long
)

@Entity(
    tableName = "settlement_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId", "period"], unique = true),
        Index(value = ["billId"], unique = true)
    ]
)
data class SettlementSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val billId: Long,
    val period: String, // YYYY-MM
    val grossBillPaise: Long,
    val openingDuePaise: Long,
    val advanceAdjustedPaise: Long,
    val paidAtSettlePaise: Long,
    val closingDuePaise: Long,
    val settledAtMillis: Long = System.currentTimeMillis()
)
