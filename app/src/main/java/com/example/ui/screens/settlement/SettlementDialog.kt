package com.example.ui.screens.settlement

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.model.PaymentMethod
import com.example.data.repository.SettlementCalculation
import com.example.ui.BillBuxViewModel
import com.example.ui.theme.BillBuxGoldTertiary
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.util.FinancialMath
import com.example.util.PdfSlipGenerator

@Composable
fun SettlementDialog(
    initialPersonId: Long? = null,
    viewModel: BillBuxViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val people by viewModel.activePeople.collectAsState()
    var selectedPersonId by remember {
        mutableStateOf(initialPersonId ?: people.firstOrNull()?.id)
    }

    var periodStr by remember { mutableStateOf(FinancialMath.getCurrentPeriodStr()) }
    var additionsInput by remember { mutableStateOf("0") }
    var amountToPayInput by remember { mutableStateOf("") }
    var advanceToAdjustInput by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var note by remember { mutableStateOf("") }

    var calculation by remember { mutableStateOf<SettlementCalculation?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    fun refreshCalculation() {
        val pid = selectedPersonId ?: return
        val additionsPaise = FinancialMath.parseRupeesToPaise(additionsInput)
        viewModel.getSettlementCalculation(pid, periodStr, additionsPaise) { calc ->
            calculation = calc
            if (amountToPayInput.isEmpty()) {
                amountToPayInput = (calc.finalPayablePaise / 100.0).toString()
            }
            if (advanceToAdjustInput.isEmpty()) {
                advanceToAdjustInput = (calc.advanceToAdjustPaise / 100.0).toString()
            }
        }
    }

    LaunchedEffect(selectedPersonId, periodStr, additionsInput) {
        refreshCalculation()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Monthly Settlement",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (people.isEmpty()) {
                    Text(
                        text = "Please add a worker or vendor first.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                    return@Column
                }

                // Person Selection Chips
                Text("Select Person", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF334155))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(people) { p ->
                        val isSelected = p.id == selectedPersonId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                                .clickable {
                                    selectedPersonId = p.id
                                    amountToPayInput = ""
                                    advanceToAdjustInput = ""
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = p.name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }

                // Period Input
                OutlinedTextField(
                    value = periodStr,
                    onValueChange = {
                        periodStr = it
                        amountToPayInput = ""
                        advanceToAdjustInput = ""
                    },
                    label = { Text("Billing Period (YYYY-MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Additions / Bonus Input
                OutlinedTextField(
                    value = additionsInput,
                    onValueChange = { additionsInput = it },
                    label = { Text("Additions / Bonus (₹)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp)
                )

                // Calculation Breakdown Summary Card
                val calc = calculation
                if (calc != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Summary Breakdown",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF0F172A)
                            )

                            SummaryLine("Base Salary / Rate", FinancialMath.formatRupees(calc.baseAmountPaise))
                            if (calc.leaveDeductionPaise > 0) {
                                SummaryLine(
                                    "Leave Deduction (${calc.unpaidLeaveDays + calc.absentDays} days)",
                                    "- ${FinancialMath.formatRupees(calc.leaveDeductionPaise)}",
                                    color = Color(0xFFEF4444)
                                )
                            }
                            if (calc.additionsPaise > 0) {
                                SummaryLine(
                                    "Additions / Bonus",
                                    "+ ${FinancialMath.formatRupees(calc.additionsPaise)}",
                                    color = BillBuxGreenPrimary
                                )
                            }
                            SummaryLine(
                                "Gross Accrued Bill",
                                FinancialMath.formatRupees(calc.grossBillPaise),
                                isBold = true
                            )

                            if (calc.openingDuePaise > 0) {
                                SummaryLine(
                                    "Previous Unpaid Dues",
                                    "+ ${FinancialMath.formatRupees(calc.openingDuePaise)}"
                                )
                            }
                            if (calc.availableAdvancePaise > 0) {
                                SummaryLine(
                                    "Advance Available",
                                    FinancialMath.formatRupees(calc.availableAdvancePaise),
                                    color = BillBuxGoldTertiary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFD1FAE5))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Final Net Payable", fontWeight = FontWeight.Bold, color = Color(0xFF065F46), fontSize = 13.sp)
                                    Text(FinancialMath.formatRupees(calc.finalPayablePaise), fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46), fontSize = 15.sp)
                                }
                            }
                        }
                    }

                    // Adjustment Inputs
                    OutlinedTextField(
                        value = advanceToAdjustInput,
                        onValueChange = { advanceToAdjustInput = it },
                        label = { Text("Advance to Adjust (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = amountToPayInput,
                        onValueChange = { amountToPayInput = it },
                        label = { Text("Amount Paid in Settlement (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settlement_pay_amount"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Payment Method
                    Text("Payment Method", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF334155))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMethod.values().forEach { pm ->
                            val isSelected = paymentMethod == pm
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF0F4C3A) else Color(0xFFF1F5F9))
                                    .clickable { paymentMethod = pm }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pm.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color(0xFF475569)
                                )
                            }
                        }
                    }

                    // PDF Button
                    OutlinedButton(
                        onClick = {
                            try {
                                val paidPaise = FinancialMath.parseRupeesToPaise(amountToPayInput)
                                val file = PdfSlipGenerator.generateSettlementSlipPdf(
                                    context = context,
                                    calc = calc,
                                    settledAmountPaise = paidPaise,
                                    paymentMethodName = paymentMethod.displayName
                                )
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                val chooser = Intent.createChooser(shareIntent, "Share BillBux Salary Slip").apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(chooser)
                            } catch (e: Exception) {
                                errorMessage = "Unable to share PDF: ${e.localizedMessage ?: "Unknown error"}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = BillBuxGreenPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("  Generate & Share Bill (PDF)", color = BillBuxGreenPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedPersonId == null || calculation == null) {
                        errorMessage = "Please select a person and calculate settlement."
                        return@Button
                    }
                    showConfirmDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
                enabled = selectedPersonId != null && calculation != null,
                modifier = Modifier.testTag("mark_settled_button")
            ) {
                Text("Mark as Settled", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    calculation?.let { calc ->
        if (showConfirmDialog) {
            val paidPaise = FinancialMath.parseRupeesToPaise(amountToPayInput)
            val advAdjustPaise = FinancialMath.parseRupeesToPaise(advanceToAdjustInput)

        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Monthly Settlement", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Settle ${calc.person.name} for period $periodStr?\n\n" +
                            "• Net Payable: ${FinancialMath.formatRupees(calc.finalPayablePaise)}\n" +
                            "• Advance Adjusted: ${FinancialMath.formatRupees(advAdjustPaise)}\n" +
                            "• Payment Recorded: ${FinancialMath.formatRupees(paidPaise)}\n\n" +
                            "This will finalize the ledger snapshot for this month."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        viewModel.executeSettlement(
                            personId = calc.person.id,
                            period = periodStr,
                            amountPaidPaise = paidPaise,
                            advanceToAdjustPaise = advAdjustPaise,
                            method = paymentMethod,
                            note = note.trim().ifBlank { null },
                            onSuccess = { onDismiss() },
                            onError = { errorMessage = it }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary)
                ) {
                    Text("Confirm Settlement", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDialog = false }) {
                    Text("Back")
                }
            }
        )
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    isBold: Boolean = false,
    color: Color = Color(0xFF0F172A)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF475569),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            textAlign = TextAlign.End
        )
    }
}
