package com.example.util

import android.content.Context
import com.example.data.entity.PaymentEntity
import com.example.data.entity.PersonEntity
import java.io.File
import java.io.FileOutputStream

object CsvExporter {
    fun exportTransactionsCsv(
        context: Context,
        payments: List<PaymentEntity>,
        peopleMap: Map<Long, PersonEntity>
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "BillBux_Transactions_${FinancialMath.getTodayDateStr()}.csv")

        FileOutputStream(file).use { fos ->
            val header = "Transaction ID,Date,Person Name,Service,Payment Type,Payment Method,Amount (INR),Note\n"
            fos.write(header.toByteArray(Charsets.UTF_8))

            for (p in payments) {
                val person = peopleMap[p.personId]
                val name = (person?.name ?: "Unknown").replace(",", " ")
                val service = (person?.serviceType?.displayName ?: "Other").replace(",", " ")
                val rupees = (p.amountPaise / 100.0).toString()
                val note = (p.note ?: "").replace(",", " ").replace("\n", " ")

                val row = "${p.id},${p.dateStr},$name,$service,${p.type.displayName},${p.method.displayName},$rupees,$note\n"
                fos.write(row.toByteArray(Charsets.UTF_8))
            }
        }
        return file
    }
}
