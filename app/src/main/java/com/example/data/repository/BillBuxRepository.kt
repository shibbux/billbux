package com.example.data.repository

import com.example.data.BillBuxDatabase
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
import com.example.util.FinancialMath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

data class PersonFinancialSummary(
    val person: PersonEntity,
    val pendingDuesPaise: Long,
    val availableAdvancePaise: Long,
    val totalBilledPaise: Long,
    val totalPaidPaise: Long,
    val currentMonthBillPaise: Long
)

data class DashboardSummary(
    val totalPendingPaise: Long,
    val totalPaidThisMonthPaise: Long,
    val currentMonthBillsPaise: Long,
    val totalActivePeople: Int,
    val totalAvailableAdvancePaise: Long
)

data class SettlementCalculation(
    val person: PersonEntity,
    val period: String,
    val baseAmountPaise: Long,
    val presentDays: Int,
    val absentDays: Int,
    val paidLeaveDays: Int,
    val unpaidLeaveDays: Int,
    val leaveDeductionPaise: Long,
    val additionsPaise: Long,
    val grossBillPaise: Long,
    val openingDuePaise: Long,
    val availableAdvancePaise: Long,
    val advanceToAdjustPaise: Long,
    val finalPayablePaise: Long
)

class BillBuxRepository(private val db: BillBuxDatabase) {
    val peopleFlow: Flow<List<PersonEntity>> = db.personDao().getAllActive()
    val allPeopleFlow: Flow<List<PersonEntity>> = db.personDao().getAll()
    val paymentsFlow: Flow<List<PaymentEntity>> = db.paymentDao().getAll()
    val recentPaymentsFlow: Flow<List<PaymentEntity>> = db.paymentDao().getRecent(10)
    val billsFlow: Flow<List<BillEntity>> = db.billDao().getAll()

    suspend fun insertPerson(person: PersonEntity): Long = db.personDao().insert(person)
    suspend fun updatePerson(person: PersonEntity) = db.personDao().update(person)
    suspend fun setPersonArchived(id: Long, archived: Boolean) = db.personDao().setArchived(id, archived)
    suspend fun getPersonById(id: Long): PersonEntity? = db.personDao().getByIdSync(id)

    fun getAttendanceForPersonAndMonth(personId: Long, monthPrefix: String): Flow<List<AttendanceEntity>> =
        db.attendanceDao().getForPersonAndMonth(personId, monthPrefix)

    fun getAttendanceForDate(dateStr: String): Flow<List<AttendanceEntity>> =
        db.attendanceDao().getForDate(dateStr)

    suspend fun markAttendance(personId: Long, dateStr: String, status: AttendanceStatus, note: String? = null) {
        val entity = AttendanceEntity(
            personId = personId,
            dateStr = dateStr,
            status = status,
            note = note
        )
        db.attendanceDao().insertOrUpdate(entity)
    }

    fun getQuantityEntriesForPersonAndMonth(personId: Long, monthPrefix: String): Flow<List<QuantityEntryEntity>> =
        db.quantityEntryDao().getForPersonAndMonth(personId, monthPrefix)

    fun getQuantityEntriesForDate(dateStr: String): Flow<List<QuantityEntryEntity>> =
        db.quantityEntryDao().getForDate(dateStr)

    suspend fun recordQuantityEntry(
        personId: Long,
        dateStr: String,
        qtyMilli: Long,
        ratePaise: Long,
        isSkipped: Boolean = false,
        note: String? = null
    ): Long {
        val amount = if (isSkipped) 0L else FinancialMath.calculateQuantityAmount(qtyMilli, ratePaise)
        val entity = QuantityEntryEntity(
            personId = personId,
            dateStr = dateStr,
            qtyMilli = if (isSkipped) 0L else qtyMilli,
            ratePaise = ratePaise,
            amountPaise = amount,
            isSkipped = isSkipped,
            note = note
        )
        return db.quantityEntryDao().insertOrUpdate(entity)
    }

    suspend fun computeAccruedBillForMonth(personId: Long, period: String): Long {
        val person = db.personDao().getByIdSync(personId) ?: return 0L
        return when (person.billingType) {
            BillingType.MONTHLY_SALARY -> {
                val attendances = db.attendanceDao().getForPersonAndMonthSync(personId, period)
                val daysInMonth = FinancialMath.getDaysInPeriod(period)
                var unpaidCount = 0
                var absentCount = 0
                var paidLeaveCount = 0
                for (a in attendances) {
                    when (a.status) {
                        AttendanceStatus.UNPAID_LEAVE -> unpaidCount++
                        AttendanceStatus.ABSENT -> absentCount++
                        AttendanceStatus.PAID_LEAVE -> paidLeaveCount++
                        AttendanceStatus.PRESENT -> {}
                    }
                }
                val excessPaidLeave = maxOf(0, paidLeaveCount - person.paidLeavesAllowedPerMonth)
                val totalDeductibleDays = unpaidCount + absentCount + excessPaidLeave
                val deduction = FinancialMath.calculateUnpaidLeaveDeduction(
                    person.baseRatePaise,
                    totalDeductibleDays,
                    daysInMonth
                )
                maxOf(0L, person.baseRatePaise - deduction)
            }
            BillingType.DAILY_RATE -> {
                val attendances = db.attendanceDao().getForPersonAndMonthSync(personId, period)
                var presentDays = 0
                var paidDays = 0
                for (a in attendances) {
                    if (a.status == AttendanceStatus.PRESENT) presentDays++
                    if (a.status == AttendanceStatus.PAID_LEAVE && person.isDailyPaidLeaveEligible) paidDays++
                }
                val billableDays = presentDays + paidDays
                billableDays.toLong() * person.baseRatePaise
            }
            BillingType.QUANTITY_BASED -> {
                val entries = db.quantityEntryDao().getForPersonAndMonthSync(personId, period)
                entries.filter { !it.isSkipped }.sumOf { it.amountPaise }
            }
        }
    }

    suspend fun getOrCreateBill(personId: Long, period: String, additionsPaise: Long = 0L): BillEntity {
        val existing = db.billDao().getForPersonAndPeriod(personId, period)
        if (existing != null) return existing

        val person = db.personDao().getByIdSync(personId)
            ?: throw IllegalArgumentException("Person not found")

        val gross = computeAccruedBillForMonth(personId, period) + additionsPaise
        val baseAmount = when (person.billingType) {
            BillingType.MONTHLY_SALARY -> person.baseRatePaise
            else -> gross
        }
        val deductions = maxOf(0L, baseAmount - gross + additionsPaise)

        val newBill = BillEntity(
            personId = personId,
            period = period,
            grossPaise = gross,
            baseAmountPaise = baseAmount,
            deductionsPaise = deductions,
            additionsPaise = additionsPaise,
            status = if (gross == 0L) BillStatus.PAID else BillStatus.UNPAID
        )
        val id = db.billDao().insert(newBill)
        return newBill.copy(id = id)
    }

    suspend fun getPersonSummary(personId: Long): PersonFinancialSummary {
        val person = db.personDao().getByIdSync(personId) ?: throw IllegalArgumentException("Person not found")
        val currentPeriod = FinancialMath.getCurrentPeriodStr()

        // 1. Get all bills
        val bills = db.billDao().getAllSync().filter { it.personId == personId }
        val currentMonthBill = computeAccruedBillForMonth(personId, currentPeriod)

        val totalBilled = bills.sumOf { it.grossPaise }

        // 2. Get all payments
        val payments = db.paymentDao().getForPersonSync(personId)
        val allAllocations = db.paymentAllocationDao().getAllSync()
        val billIds = bills.map { it.id }.toSet()
        val personAllocations = allAllocations.filter { it.billId in billIds }

        // Total paid against bills = sum of allocations
        val totalPaid = personAllocations.sumOf { it.allocatedPaise }

        // Advances
        val advancesGiven = payments.filter { it.type == PaymentType.ADVANCE_GIVEN }.sumOf { it.amountPaise }
        val advancesAdjusted = payments.filter { it.type == PaymentType.ADVANCE_ADJUSTMENT }.sumOf { it.amountPaise }
        val availableAdvance = maxOf(0L, advancesGiven - advancesAdjusted)

        // Pending dues
        val pendingDues = maxOf(0L, totalBilled - totalPaid)

        return PersonFinancialSummary(
            person = person,
            pendingDuesPaise = pendingDues,
            availableAdvancePaise = availableAdvance,
            totalBilledPaise = totalBilled,
            totalPaidPaise = totalPaid,
            currentMonthBillPaise = currentMonthBill
        )
    }

    suspend fun calculateSettlement(personId: Long, period: String, additionsPaise: Long = 0L): SettlementCalculation {
        val person = db.personDao().getByIdSync(personId) ?: throw IllegalArgumentException("Person not found")
        val attendances = db.attendanceDao().getForPersonAndMonthSync(personId, period)
        val daysInMonth = FinancialMath.getDaysInPeriod(period)

        var presentDays = 0
        var absentDays = 0
        var paidLeaveDays = 0
        var unpaidLeaveDays = 0

        for (a in attendances) {
            when (a.status) {
                AttendanceStatus.PRESENT -> presentDays++
                AttendanceStatus.ABSENT -> absentDays++
                AttendanceStatus.PAID_LEAVE -> paidLeaveDays++
                AttendanceStatus.UNPAID_LEAVE -> unpaidLeaveDays++
            }
        }

        val grossBill = computeAccruedBillForMonth(personId, period) + additionsPaise
        val baseRate = person.baseRatePaise

        val leaveDeduction = if (person.billingType == BillingType.MONTHLY_SALARY) {
            val excessPaid = maxOf(0, paidLeaveDays - person.paidLeavesAllowedPerMonth)
            val deductDays = unpaidLeaveDays + absentDays + excessPaid
            FinancialMath.calculateUnpaidLeaveDeduction(baseRate, deductDays, daysInMonth)
        } else {
            0L
        }

        // Opening Dues: unpaid bills from previous periods
        val allBills = db.billDao().getAllSync().filter { it.personId == personId && it.period < period }
        val allAllocations = db.paymentAllocationDao().getAllSync()
        var openingDue = 0L
        for (b in allBills) {
            val allocated = allAllocations.filter { it.billId == b.id }.sumOf { it.allocatedPaise }
            val remaining = b.grossPaise - allocated
            if (remaining > 0) openingDue += remaining
        }

        // Available Advance
        val payments = db.paymentDao().getForPersonSync(personId)
        val advGiven = payments.filter { it.type == PaymentType.ADVANCE_GIVEN }.sumOf { it.amountPaise }
        val advAdjusted = payments.filter { it.type == PaymentType.ADVANCE_ADJUSTMENT }.sumOf { it.amountPaise }
        val availableAdvance = maxOf(0L, advGiven - advAdjusted)

        val totalGrossPayable = grossBill + openingDue
        val advanceToAdjust = minOf(availableAdvance, totalGrossPayable)
        val finalPayable = maxOf(0L, totalGrossPayable - advanceToAdjust)

        return SettlementCalculation(
            person = person,
            period = period,
            baseAmountPaise = baseRate,
            presentDays = presentDays,
            absentDays = absentDays,
            paidLeaveDays = paidLeaveDays,
            unpaidLeaveDays = unpaidLeaveDays,
            leaveDeductionPaise = leaveDeduction,
            additionsPaise = additionsPaise,
            grossBillPaise = grossBill,
            openingDuePaise = openingDue,
            availableAdvancePaise = availableAdvance,
            advanceToAdjustPaise = advanceToAdjust,
            finalPayablePaise = finalPayable
        )
    }

    suspend fun recordPayment(
        personId: Long,
        amountPaise: Long,
        type: PaymentType,
        method: PaymentMethod,
        dateStr: String = FinancialMath.getTodayDateStr(),
        note: String? = null,
        targetBillId: Long? = null
    ): Long {
        if (amountPaise <= 0L) throw IllegalArgumentException("Amount must be greater than zero")

        val paymentEntity = PaymentEntity(
            personId = personId,
            dateStr = dateStr,
            amountPaise = amountPaise,
            type = type,
            method = method,
            note = note
        )
        val paymentId = db.paymentDao().insert(paymentEntity)

        if (type == PaymentType.BILL_PAYMENT || type == PaymentType.ADVANCE_ADJUSTMENT) {
            var remainingToAllocate = amountPaise

            if (targetBillId != null) {
                val bill = db.billDao().getAllSync().find { it.id == targetBillId }
                if (bill != null) {
                    val allocations = db.paymentAllocationDao().getAllocationsForBillSync(targetBillId)
                    val alreadyAllocated = allocations.sumOf { it.allocatedPaise }
                    val billRemaining = maxOf(0L, bill.grossPaise - alreadyAllocated)
                    val allocAmount = minOf(remainingToAllocate, billRemaining)
                    if (allocAmount > 0) {
                        db.paymentAllocationDao().insert(
                            PaymentAllocationEntity(
                                paymentId = paymentId,
                                billId = targetBillId,
                                allocatedPaise = allocAmount
                            )
                        )
                        remainingToAllocate -= allocAmount
                        if (alreadyAllocated + allocAmount >= bill.grossPaise) {
                            db.billDao().update(bill.copy(status = BillStatus.PAID))
                        } else {
                            db.billDao().update(bill.copy(status = BillStatus.PARTIALLY_PAID))
                        }
                    }
                }
            }

            // FIFO allocation to oldest unpaid bills for this person
            if (remainingToAllocate > 0) {
                val openBills = db.billDao().getAllSync()
                    .filter { it.personId == personId && it.status != BillStatus.PAID }
                    .sortedBy { it.period }

                for (b in openBills) {
                    if (remainingToAllocate <= 0) break
                    val allocations = db.paymentAllocationDao().getAllocationsForBillSync(b.id)
                    val alreadyAllocated = allocations.sumOf { it.allocatedPaise }
                    val billRemaining = maxOf(0L, b.grossPaise - alreadyAllocated)
                    val allocAmount = minOf(remainingToAllocate, billRemaining)
                    if (allocAmount > 0) {
                        db.paymentAllocationDao().insert(
                            PaymentAllocationEntity(
                                paymentId = paymentId,
                                billId = b.id,
                                allocatedPaise = allocAmount
                            )
                        )
                        remainingToAllocate -= allocAmount
                        if (alreadyAllocated + allocAmount >= b.grossPaise) {
                            db.billDao().update(b.copy(status = BillStatus.PAID))
                        } else {
                            db.billDao().update(b.copy(status = BillStatus.PARTIALLY_PAID))
                        }
                    }
                }
            }
        }

        return paymentId
    }

    suspend fun executeSettlement(
        personId: Long,
        period: String,
        amountPaidPaise: Long,
        advanceToAdjustPaise: Long,
        paymentMethod: PaymentMethod = PaymentMethod.CASH,
        note: String? = null
    ): Long {
        val bill = getOrCreateBill(personId, period)
        val today = FinancialMath.getTodayDateStr()

        // 1. Advance Adjustment transaction
        if (advanceToAdjustPaise > 0) {
            recordPayment(
                personId = personId,
                amountPaise = advanceToAdjustPaise,
                type = PaymentType.ADVANCE_ADJUSTMENT,
                method = paymentMethod,
                dateStr = today,
                note = "Advance adjusted for period $period",
                targetBillId = bill.id
            )
        }

        // 2. Direct Bill Payment transaction
        if (amountPaidPaise > 0) {
            recordPayment(
                personId = personId,
                amountPaise = amountPaidPaise,
                type = PaymentType.BILL_PAYMENT,
                method = paymentMethod,
                dateStr = today,
                note = note ?: "Settlement payment for $period",
                targetBillId = bill.id
            )
        }

        // 3. Create immutable settlement snapshot
        val calc = calculateSettlement(personId, period)
        val snapshot = SettlementSnapshotEntity(
            personId = personId,
            billId = bill.id,
            period = period,
            grossBillPaise = bill.grossPaise,
            openingDuePaise = calc.openingDuePaise,
            advanceAdjustedPaise = advanceToAdjustPaise,
            paidAtSettlePaise = amountPaidPaise,
            closingDuePaise = maxOf(0L, calc.finalPayablePaise - amountPaidPaise),
            settledAtMillis = System.currentTimeMillis()
        )
        return db.settlementSnapshotDao().insert(snapshot)
    }

    suspend fun getDashboardSummary(): DashboardSummary {
        val people = db.personDao().getAllActive().first()
        val currentPeriod = FinancialMath.getCurrentPeriodStr()
        val allBills = db.billDao().getAllSync()
        val allAllocations = db.paymentAllocationDao().getAllSync()
        val allPayments = db.paymentDao().getAllSync()
        val allAttendances = db.attendanceDao().getAllSync()
        val allQuantities = db.quantityEntryDao().getAllSync()

        val billMap = allBills.groupBy { it.personId }
        val allocationMap = allAllocations.groupBy { it.billId }
        val paymentMap = allPayments.groupBy { it.personId }
        val attendanceMap = allAttendances.filter { it.dateStr.startsWith(currentPeriod) }.groupBy { it.personId }
        val quantityMap = allQuantities.filter { it.dateStr.startsWith(currentPeriod) }.groupBy { it.personId }

        val daysInMonth = FinancialMath.getDaysInPeriod(currentPeriod)

        var totalPending = 0L
        var totalAvailableAdvance = 0L
        var currentMonthBills = 0L

        for (p in people) {
            val personBills = billMap[p.id] ?: emptyList()
            val totalBilled = personBills.sumOf { it.grossPaise }

            val billIds = personBills.map { it.id }.toSet()
            val totalAllocated = billIds.sumOf { bid ->
                allocationMap[bid]?.sumOf { it.allocatedPaise } ?: 0L
            }
            val pendingDues = maxOf(0L, totalBilled - totalAllocated)
            totalPending += pendingDues

            val personPayments = paymentMap[p.id] ?: emptyList()
            val advGiven = personPayments.filter { it.type == PaymentType.ADVANCE_GIVEN }.sumOf { it.amountPaise }
            val advAdjusted = personPayments.filter { it.type == PaymentType.ADVANCE_ADJUSTMENT }.sumOf { it.amountPaise }
            val availableAdvance = maxOf(0L, advGiven - advAdjusted)
            totalAvailableAdvance += availableAdvance

            // Accrued bill for this month
            val accruedMonthBill = when (p.billingType) {
                BillingType.MONTHLY_SALARY -> {
                    val pAttendances = attendanceMap[p.id] ?: emptyList()
                    var unpaidCount = 0
                    var absentCount = 0
                    var paidLeaveCount = 0
                    for (a in pAttendances) {
                        when (a.status) {
                            AttendanceStatus.UNPAID_LEAVE -> unpaidCount++
                            AttendanceStatus.ABSENT -> absentCount++
                            AttendanceStatus.PAID_LEAVE -> paidLeaveCount++
                            AttendanceStatus.PRESENT -> {}
                        }
                    }
                    val excessPaidLeave = maxOf(0, paidLeaveCount - p.paidLeavesAllowedPerMonth)
                    val totalDeductibleDays = unpaidCount + absentCount + excessPaidLeave
                    val deduction = FinancialMath.calculateUnpaidLeaveDeduction(
                        p.baseRatePaise,
                        totalDeductibleDays,
                        daysInMonth
                    )
                    maxOf(0L, p.baseRatePaise - deduction)
                }
                BillingType.DAILY_RATE -> {
                    val pAttendances = attendanceMap[p.id] ?: emptyList()
                    var presentDays = 0
                    var paidDays = 0
                    for (a in pAttendances) {
                        if (a.status == AttendanceStatus.PRESENT) presentDays++
                        if (a.status == AttendanceStatus.PAID_LEAVE && p.isDailyPaidLeaveEligible) paidDays++
                    }
                    (presentDays + paidDays).toLong() * p.baseRatePaise
                }
                BillingType.QUANTITY_BASED -> {
                    val pQuantities = quantityMap[p.id] ?: emptyList()
                    pQuantities.filter { !it.isSkipped }.sumOf { it.amountPaise }
                }
            }
            currentMonthBills += accruedMonthBill
        }

        val currentMonthPayments = allPayments
            .filter { it.dateStr.startsWith(currentPeriod) && it.type == PaymentType.BILL_PAYMENT }
            .sumOf { it.amountPaise }

        return DashboardSummary(
            totalPendingPaise = totalPending,
            totalPaidThisMonthPaise = currentMonthPayments,
            currentMonthBillsPaise = currentMonthBills,
            totalActivePeople = people.size,
            totalAvailableAdvancePaise = totalAvailableAdvance
        )
    }
}
