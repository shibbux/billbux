package com.example.util

import android.content.Context
import com.example.data.BillBuxDatabase
import com.example.data.UserPreferences
import com.example.data.entity.AttendanceEntity
import com.example.data.entity.BillEntity
import com.example.data.entity.PaymentAllocationEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.PersonEntity
import com.example.data.entity.QuantityEntryEntity
import com.example.data.entity.SettlementSnapshotEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.BillStatus
import com.example.data.model.BillingType
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.data.model.ServiceType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class BackupValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val peopleCount: Int = 0,
    val attendanceCount: Int = 0,
    val quantityCount: Int = 0,
    val paymentsCount: Int = 0,
    val settlementsCount: Int = 0,
    val userName: String? = null
)

object BackupManager {

    suspend fun createBackupJson(context: Context, db: BillBuxDatabase, prefs: UserPreferences): File {
        val root = JSONObject()
        root.put("app", "BillBux")
        root.put("schemaVersion", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())
        root.put("userName", prefs.getUserName())

        // 1. People
        val people = db.personDao().getAllSync()
        val peopleArray = JSONArray()
        for (p in people) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("phone", p.phone ?: "")
                put("serviceType", p.serviceType.name)
                put("billingType", p.billingType.name)
                put("baseRatePaise", p.baseRatePaise)
                put("unit", p.unit)
                put("paidLeavesAllowedPerMonth", p.paidLeavesAllowedPerMonth)
                put("isDailyPaidLeaveEligible", p.isDailyPaidLeaveEligible)
                put("startDate", p.startDate)
                put("paymentDueDayOfMonth", p.paymentDueDayOfMonth)
                put("notes", p.notes ?: "")
                put("isArchived", p.isArchived)
            }
            peopleArray.put(obj)
        }
        root.put("people", peopleArray)

        // 2. Attendance
        val attendance = db.attendanceDao().getAllSync()
        val attendanceArray = JSONArray()
        for (a in attendance) {
            val obj = JSONObject().apply {
                put("id", a.id)
                put("personId", a.personId)
                put("dateStr", a.dateStr)
                put("status", a.status.name)
                put("note", a.note ?: "")
            }
            attendanceArray.put(obj)
        }
        root.put("attendance", attendanceArray)

        // 3. Quantity Entries
        val quantities = db.quantityEntryDao().getAllSync()
        val quantitiesArray = JSONArray()
        for (q in quantities) {
            val obj = JSONObject().apply {
                put("id", q.id)
                put("personId", q.personId)
                put("dateStr", q.dateStr)
                put("qtyMilli", q.qtyMilli)
                put("ratePaise", q.ratePaise)
                put("amountPaise", q.amountPaise)
                put("isSkipped", q.isSkipped)
                put("note", q.note ?: "")
            }
            quantitiesArray.put(obj)
        }
        root.put("quantityEntries", quantitiesArray)

        // 4. Bills
        val bills = db.billDao().getAllSync()
        val billsArray = JSONArray()
        for (b in bills) {
            val obj = JSONObject().apply {
                put("id", b.id)
                put("personId", b.personId)
                put("period", b.period)
                put("grossPaise", b.grossPaise)
                put("baseAmountPaise", b.baseAmountPaise)
                put("deductionsPaise", b.deductionsPaise)
                put("additionsPaise", b.additionsPaise)
                put("status", b.status.name)
                put("note", b.note ?: "")
            }
            billsArray.put(obj)
        }
        root.put("bills", billsArray)

        // 5. Payments
        val payments = db.paymentDao().getAllSync()
        val paymentsArray = JSONArray()
        for (p in payments) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("personId", p.personId)
                put("dateStr", p.dateStr)
                put("amountPaise", p.amountPaise)
                put("type", p.type.name)
                put("method", p.method.name)
                put("note", p.note ?: "")
                put("appliedMonth", p.appliedMonth ?: "")
            }
            paymentsArray.put(obj)
        }
        root.put("payments", paymentsArray)

        // 6. Allocations
        val allocations = db.paymentAllocationDao().getAllSync()
        val allocationsArray = JSONArray()
        for (al in allocations) {
            val obj = JSONObject().apply {
                put("id", al.id)
                put("paymentId", al.paymentId)
                put("billId", al.billId)
                put("allocatedPaise", al.allocatedPaise)
            }
            allocationsArray.put(obj)
        }
        root.put("paymentAllocations", allocationsArray)

        // 7. Settlements
        val settlements = db.settlementSnapshotDao().getAllSync()
        val settlementsArray = JSONArray()
        for (s in settlements) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("personId", s.personId)
                put("billId", s.billId)
                put("period", s.period)
                put("grossBillPaise", s.grossBillPaise)
                put("openingDuePaise", s.openingDuePaise)
                put("advanceAdjustedPaise", s.advanceAdjustedPaise)
                put("paidAtSettlePaise", s.paidAtSettlePaise)
                put("closingDuePaise", s.closingDuePaise)
                put("settledAtMillis", s.settledAtMillis)
            }
            settlementsArray.put(obj)
        }
        root.put("settlements", settlementsArray)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val backupFile = File(exportDir, "BillBux_Backup_${FinancialMath.getTodayDateStr()}.json")
        FileOutputStream(backupFile).use { fos ->
            fos.write(root.toString(2).toByteArray(Charsets.UTF_8))
        }
        return backupFile
    }

    fun validateBackupJson(jsonString: String): BackupValidationResult {
        return try {
            val root = JSONObject(jsonString)
            if (!root.has("app") || root.getString("app") != "BillBux") {
                return BackupValidationResult(isValid = false, errorMessage = "Invalid file: not a BillBux backup.")
            }
            val peopleCount = root.optJSONArray("people")?.length() ?: 0
            val attendanceCount = root.optJSONArray("attendance")?.length() ?: 0
            val quantityCount = root.optJSONArray("quantityEntries")?.length() ?: 0
            val paymentsCount = root.optJSONArray("payments")?.length() ?: 0
            val settlementsCount = root.optJSONArray("settlements")?.length() ?: 0
            val userName = root.optString("userName", null)

            BackupValidationResult(
                isValid = true,
                peopleCount = peopleCount,
                attendanceCount = attendanceCount,
                quantityCount = quantityCount,
                paymentsCount = paymentsCount,
                settlementsCount = settlementsCount,
                userName = userName
            )
        } catch (e: Exception) {
            BackupValidationResult(isValid = false, errorMessage = "Failed to parse JSON: ${e.message}")
        }
    }

    suspend fun restoreBackupJson(
        jsonString: String,
        db: BillBuxDatabase,
        prefs: UserPreferences
    ): Boolean {
        val root = JSONObject(jsonString)
        val userName = root.optString("userName", "")
        if (userName.isNotBlank()) {
            prefs.saveOnboarding(userName)
        }

        // Restore People
        val peopleArray = root.optJSONArray("people")
        if (peopleArray != null) {
            for (i in 0 until peopleArray.length()) {
                val obj = peopleArray.getJSONObject(i)
                val p = PersonEntity(
                    id = obj.optLong("id", 0L),
                    name = obj.getString("name"),
                    phone = obj.optString("phone", "").ifBlank { null },
                    serviceType = ServiceType.valueOf(obj.getString("serviceType")),
                    billingType = BillingType.valueOf(obj.getString("billingType")),
                    baseRatePaise = obj.getLong("baseRatePaise"),
                    unit = obj.optString("unit", "month"),
                    paidLeavesAllowedPerMonth = obj.optInt("paidLeavesAllowedPerMonth", 0),
                    isDailyPaidLeaveEligible = obj.optBoolean("isDailyPaidLeaveEligible", false),
                    startDate = obj.getString("startDate"),
                    paymentDueDayOfMonth = obj.optInt("paymentDueDayOfMonth", 1),
                    notes = obj.optString("notes", "").ifBlank { null },
                    isArchived = obj.optBoolean("isArchived", false)
                )
                db.personDao().insert(p)
            }
        }

        // Restore Attendance
        val attendanceArray = root.optJSONArray("attendance")
        if (attendanceArray != null) {
            for (i in 0 until attendanceArray.length()) {
                val obj = attendanceArray.getJSONObject(i)
                val a = AttendanceEntity(
                    id = obj.optLong("id", 0L),
                    personId = obj.getLong("personId"),
                    dateStr = obj.getString("dateStr"),
                    status = AttendanceStatus.valueOf(obj.getString("status")),
                    note = obj.optString("note", "").ifBlank { null }
                )
                db.attendanceDao().insertOrUpdate(a)
            }
        }

        // Restore Quantity Entries
        val quantityArray = root.optJSONArray("quantityEntries")
        if (quantityArray != null) {
            for (i in 0 until quantityArray.length()) {
                val obj = quantityArray.getJSONObject(i)
                val q = QuantityEntryEntity(
                    id = obj.optLong("id", 0L),
                    personId = obj.getLong("personId"),
                    dateStr = obj.getString("dateStr"),
                    qtyMilli = obj.getLong("qtyMilli"),
                    ratePaise = obj.getLong("ratePaise"),
                    amountPaise = obj.getLong("amountPaise"),
                    isSkipped = obj.optBoolean("isSkipped", false),
                    note = obj.optString("note", "").ifBlank { null }
                )
                db.quantityEntryDao().insertOrUpdate(q)
            }
        }

        // Restore Bills
        val billsArray = root.optJSONArray("bills")
        if (billsArray != null) {
            for (i in 0 until billsArray.length()) {
                val obj = billsArray.getJSONObject(i)
                val b = BillEntity(
                    id = obj.optLong("id", 0L),
                    personId = obj.getLong("personId"),
                    period = obj.getString("period"),
                    grossPaise = obj.getLong("grossPaise"),
                    baseAmountPaise = obj.getLong("baseAmountPaise"),
                    deductionsPaise = obj.optLong("deductionsPaise", 0L),
                    additionsPaise = obj.optLong("additionsPaise", 0L),
                    status = BillStatus.valueOf(obj.getString("status")),
                    note = obj.optString("note", "").ifBlank { null }
                )
                db.billDao().insert(b)
            }
        }

        // Restore Payments
        val paymentsArray = root.optJSONArray("payments")
        if (paymentsArray != null) {
            for (i in 0 until paymentsArray.length()) {
                val obj = paymentsArray.getJSONObject(i)
                val p = PaymentEntity(
                    id = obj.optLong("id", 0L),
                    personId = obj.getLong("personId"),
                    dateStr = obj.getString("dateStr"),
                    amountPaise = obj.getLong("amountPaise"),
                    type = PaymentType.valueOf(obj.getString("type")),
                    method = PaymentMethod.valueOf(obj.getString("method")),
                    note = obj.optString("note", "").ifBlank { null },
                    appliedMonth = obj.optString("appliedMonth", "").ifBlank { null }
                )
                db.paymentDao().insert(p)
            }
        }

        // Restore Payment Allocations
        val allocationsArray = root.optJSONArray("paymentAllocations")
        if (allocationsArray != null) {
            for (i in 0 until allocationsArray.length()) {
                val obj = allocationsArray.getJSONObject(i)
                val al = PaymentAllocationEntity(
                    id = obj.optLong("id", 0L),
                    paymentId = obj.getLong("paymentId"),
                    billId = obj.getLong("billId"),
                    allocatedPaise = obj.getLong("allocatedPaise")
                )
                db.paymentAllocationDao().insert(al)
            }
        }

        // Restore Settlements
        val settlementsArray = root.optJSONArray("settlements")
        if (settlementsArray != null) {
            for (i in 0 until settlementsArray.length()) {
                val obj = settlementsArray.getJSONObject(i)
                val s = SettlementSnapshotEntity(
                    id = obj.optLong("id", 0L),
                    personId = obj.getLong("personId"),
                    billId = obj.getLong("billId"),
                    period = obj.getString("period"),
                    grossBillPaise = obj.getLong("grossBillPaise"),
                    openingDuePaise = obj.getLong("openingDuePaise"),
                    advanceAdjustedPaise = obj.getLong("advanceAdjustedPaise"),
                    paidAtSettlePaise = obj.getLong("paidAtSettlePaise"),
                    closingDuePaise = obj.getLong("closingDuePaise"),
                    settledAtMillis = obj.optLong("settledAtMillis", System.currentTimeMillis())
                )
                db.settlementSnapshotDao().insert(s)
            }
        }

        return true
    }
}
