package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.repository.SettlementCalculation
import java.io.File
import java.io.FileOutputStream

object PdfSlipGenerator {

    fun generateSettlementSlipPdf(
        context: Context,
        calc: SettlementCalculation,
        settledAmountPaise: Long,
        paymentMethodName: String = "Cash"
    ): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size in points
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }

        // 1. Header Banner (Emerald Green #00875A)
        paint.color = Color.rgb(0, 135, 90)
        canvas.drawRect(0f, 0f, 595f, 100f, paint)

        // Header Text: BillBux
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BillBux", 40f, 50f, paint)

        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Monthly Settlement & Salary Slip", 40f, 75f, paint)

        paint.textSize = 12f
        canvas.drawText("Period: ${calc.period}", 450f, 50f, paint)
        canvas.drawText("Date: ${FinancialMath.getTodayDateStr()}", 450f, 75f, paint)

        var y = 140f

        // 2. Worker Details Card
        paint.color = Color.rgb(241, 245, 249) // Slate 100
        canvas.drawRoundRect(40f, y, 555f, y + 80f, 12f, 12f, paint)

        paint.color = Color.rgb(15, 23, 42) // Slate 900
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Staff / Service Details", 60f, y + 30f, paint)

        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText("Name: ${calc.person.name}", 60f, y + 55f, paint)
        canvas.drawText("Service: ${calc.person.serviceType.displayName}", 250f, y + 55f, paint)
        if (!calc.person.phone.isNullOrBlank()) {
            canvas.drawText("Phone: ${calc.person.phone}", 400f, y + 55f, paint)
        }

        y += 110f

        // 3. Attendance Summary Box
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(40f, y, 555f, y + 70f, 8f, 8f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Attendance Record (${calc.period})", 60f, y + 25f, paint)

        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(16, 185, 129) // Present Green
        canvas.drawText("Present: ${calc.presentDays} days", 60f, y + 50f, paint)

        paint.color = Color.rgb(239, 68, 68) // Absent Red
        canvas.drawText("Absent: ${calc.absentDays} days", 180f, y + 50f, paint)

        paint.color = Color.rgb(2, 132, 199) // Paid Leave Blue
        canvas.drawText("Paid Leave: ${calc.paidLeaveDays} days", 300f, y + 50f, paint)

        paint.color = Color.rgb(245, 158, 11) // Unpaid Leave Amber
        canvas.drawText("Unpaid Leave: ${calc.unpaidLeaveDays} days", 430f, y + 50f, paint)

        y += 100f

        // 4. Financial Breakdown Table
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Salary & Settlement Breakdown", 40f, y, paint)

        y += 20f

        fun drawRow(label: String, amountStr: String, isBold: Boolean = false, isDeduction: Boolean = false) {
            paint.typeface = if (isBold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = if (isBold) 14f else 13f
            paint.color = if (isDeduction) Color.rgb(239, 68, 68) else Color.rgb(30, 41, 59)
            canvas.drawText(label, 50f, y, paint)
            canvas.drawText(amountStr, 450f, y, paint)

            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 1f
            canvas.drawLine(40f, y + 8f, 555f, y + 8f, paint)
            y += 28f
        }

        drawRow("Base Salary / Monthly Rate", FinancialMath.formatRupees(calc.baseAmountPaise, showDecimal = true))

        if (calc.leaveDeductionPaise > 0) {
            drawRow("Leave Deduction (Pro-rata actual days)", "- ${FinancialMath.formatRupees(calc.leaveDeductionPaise, showDecimal = true)}", isDeduction = true)
        }
        if (calc.additionsPaise > 0) {
            drawRow("Additions / Bonus", "+ ${FinancialMath.formatRupees(calc.additionsPaise, showDecimal = true)}")
        }

        drawRow("Net Accrued Bill for Period", FinancialMath.formatRupees(calc.grossBillPaise, showDecimal = true), isBold = true)

        if (calc.openingDuePaise > 0) {
            drawRow("Previous Unpaid Dues (Opening Balance)", "+ ${FinancialMath.formatRupees(calc.openingDuePaise, showDecimal = true)}")
        }

        if (calc.advanceToAdjustPaise > 0) {
            drawRow("Advance Adjusted from Balance", "- ${FinancialMath.formatRupees(calc.advanceToAdjustPaise, showDecimal = true)}", isDeduction = true)
        }

        y += 10f

        // Final Payable Highlight
        paint.color = Color.rgb(209, 250, 229) // Green Container
        canvas.drawRoundRect(40f, y, 555f, y + 60f, 10f, 10f, paint)

        paint.color = Color.rgb(6, 78, 59)
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Final Net Payable Amount", 60f, y + 36f, paint)
        paint.textSize = 18f
        canvas.drawText(FinancialMath.formatRupees(calc.finalPayablePaise, showDecimal = true), 420f, y + 36f, paint)

        y += 85f

        // 5. Payment Recorded Section
        paint.color = Color.rgb(241, 245, 249)
        canvas.drawRoundRect(40f, y, 555f, y + 60f, 8f, 8f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Payment Settled: ${FinancialMath.formatRupees(settledAmountPaise, showDecimal = true)}", 60f, y + 26f, paint)
        canvas.drawText("Payment Method: $paymentMethodName", 60f, y + 46f, paint)

        val closingDue = maxOf(0L, calc.finalPayablePaise - settledAmountPaise)
        paint.color = if (closingDue == 0L) Color.rgb(16, 185, 129) else Color.rgb(239, 68, 68)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Status: ${if (closingDue == 0L) "Fully Settled" else "Pending Due: ${FinancialMath.formatRupees(closingDue)}"}", 350f, y + 36f, paint)

        // 6. Footer Note
        paint.color = Color.rgb(148, 163, 184)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText("Generated by BillBux — Household Accounting App. All records persistent & offline.", 100f, 790f, paint)

        document.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val sanitizedName = calc.person.name.replace(Regex("[^a-zA-Z0-9]"), "_")
        val file = File(exportDir, "BillBux_Slip_${sanitizedName}_${calc.period}.pdf")

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        return file
    }
}
