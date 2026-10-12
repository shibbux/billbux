package com.example

import com.example.util.FinancialMath
import org.junit.Assert.assertEquals
import org.junit.Test

class BillBuxAccountingTest {

    @Test
    fun testExample1_PartiallyPaidBill() {
        val baseSalaryPaise = 1_000_000L // ₹10,000
        val grossBillPaise = baseSalaryPaise
        val payment1Paise = 400_000L // ₹4,000

        val remainingDuePaise = grossBillPaise - payment1Paise
        assertEquals(600_000L, remainingDuePaise)
        assertEquals("₹ 6,000", FinancialMath.formatRupees(remainingDuePaise))
    }

    @Test
    fun testExample2_AdvanceFollowedByAdjustment() {
        val advanceGivenPaise = 200_000L // ₹2,000
        val grossBillPaise = 1_000_000L // ₹10,000

        val advanceToAdjustPaise = 150_000L // ₹1,500
        val remainingAdvancePaise = advanceGivenPaise - advanceToAdjustPaise
        assertEquals(50_000L, remainingAdvancePaise) // ₹500

        val remainingBillPayablePaise = grossBillPaise - advanceToAdjustPaise
        assertEquals(850_000L, remainingBillPayablePaise) // ₹8,500

        val cashPaymentPaise = 850_000L
        val totalAppliedToBill = advanceToAdjustPaise + cashPaymentPaise
        val finalBillPending = grossBillPaise - totalAppliedToBill
        assertEquals(0L, finalBillPending)
    }

    @Test
    fun testExample3_PreviousMonthOutstandingBalance() {
        val sepBillPaise = 1_000_000L
        val sepPaidPaise = 700_000L
        val openingDueForOctPaise = sepBillPaise - sepPaidPaise
        assertEquals(300_000L, openingDueForOctPaise) // ₹3,000

        val octGrossBillPaise = 1_000_000L // ₹10,000
        val totalGrossPayableOct = octGrossBillPaise + openingDueForOctPaise
        assertEquals(1_300_000L, totalGrossPayableOct) // ₹13,000
    }

    @Test
    fun testExample4_UnpaidLeaveIn31DayMonth() {
        val baseSalaryPaise = 1_200_000L // ₹12,000
        val daysInMonth = 31
        val unpaidDays = 3

        // round((3 * 1,200,000) / 31) = round(116,129.03) = 116,129 paise
        val deductionPaise = FinancialMath.calculateUnpaidLeaveDeduction(baseSalaryPaise, unpaidDays, daysInMonth)
        assertEquals(116_129L, deductionPaise) // ₹1,161.29

        val netBillPaise = baseSalaryPaise - deductionPaise
        assertEquals(1_083_871L, netBillPaise) // ₹10,838.71
        assertEquals("₹ 10,838.71", FinancialMath.formatRupees(netBillPaise, showDecimal = true))
    }

    @Test
    fun testExample5_PaidLeaveVsUnpaidLeave() {
        val baseSalaryPaise = 1_200_000L // ₹12,000
        val daysInMonth = 31

        // Allowed 2 paid leaves, 2 taken -> deduction = 0
        val paidLeaveDeduction = FinancialMath.calculateUnpaidLeaveDeduction(baseSalaryPaise, 0, daysInMonth)
        assertEquals(0L, paidLeaveDeduction)

        // 1 unpaid leave day
        val unpaidLeaveDeduction = FinancialMath.calculateUnpaidLeaveDeduction(baseSalaryPaise, 1, daysInMonth)
        assertEquals(38_710L, unpaidLeaveDeduction) // ₹387.10

        val netBillPaise = baseSalaryPaise - unpaidLeaveDeduction
        assertEquals(1_161_290L, netBillPaise) // ₹11,612.90
    }

    @Test
    fun testQuantityCalculation_FixedPointMilliUnits() {
        // 2.500 litres at ₹60.00 (6,000 paise/litre)
        val qtyMilli1 = 2500L
        val ratePaise1 = 6000L
        val amount1 = FinancialMath.calculateQuantityAmount(qtyMilli1, ratePaise1)
        assertEquals(15_000L, amount1) // ₹150.00
        assertEquals("₹ 150", FinancialMath.formatRupees(amount1))

        // 0.750 kg at ₹135.00 (13,500 paise/kg)
        val qtyMilli2 = 750L
        val ratePaise2 = 13500L
        val amount2 = FinancialMath.calculateQuantityAmount(qtyMilli2, ratePaise2)
        // (750 * 13500 + 500) / 1000 = (10,125,000 + 500) / 1000 = 10,125 paise
        assertEquals(10_125L, amount2) // ₹101.25
        assertEquals("₹ 101.25", FinancialMath.formatRupees(amount2, showDecimal = true))
    }

    @Test
    fun testLeapYearAndMonthLengths() {
        assertEquals(29, FinancialMath.getDaysInMonth(2024, 2))
        assertEquals(28, FinancialMath.getDaysInMonth(2025, 2))
        assertEquals(30, FinancialMath.getDaysInMonth(2026, 4))
        assertEquals(31, FinancialMath.getDaysInMonth(2026, 10))
    }

    @Test
    fun testIndianNumberFormatting() {
        assertEquals("₹ 12,450", FinancialMath.formatRupees(1_245_000L))
        assertEquals("₹ 1,12,450", FinancialMath.formatRupees(11_245_000L))
        assertEquals("₹ 500", FinancialMath.formatRupees(50_000L))
        assertEquals("₹ 0", FinancialMath.formatRupees(0L))
    }
}
