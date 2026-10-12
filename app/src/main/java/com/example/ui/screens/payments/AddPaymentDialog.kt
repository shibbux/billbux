package com.example.ui.screens.payments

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentType
import com.example.ui.BillBuxViewModel
import com.example.ui.theme.BillBuxGoldTertiary
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.util.FinancialMath

@Composable
fun AddPaymentDialog(
    initialPersonId: Long? = null,
    viewModel: BillBuxViewModel,
    onDismiss: () -> Unit
) {
    val people by viewModel.activePeople.collectAsState()
    var selectedPersonId by remember {
        mutableStateOf(initialPersonId ?: people.firstOrNull()?.id)
    }

    var amountInput by remember { mutableStateOf("") }
    var paymentType by remember { mutableStateOf(PaymentType.BILL_PAYMENT) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var dateStr by remember { mutableStateOf(FinancialMath.getTodayDateStr()) }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Record Payment / Advance",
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
                                .clickable { selectedPersonId = p.id }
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

                // Payment Type Toggle: Bill Payment vs Advance Given
                Text("Transaction Type", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF334155))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentType == PaymentType.BILL_PAYMENT) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                            .clickable { paymentType = PaymentType.BILL_PAYMENT }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Bill Payment",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (paymentType == PaymentType.BILL_PAYMENT) Color.White else Color(0xFF475569)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentType == PaymentType.ADVANCE_GIVEN) BillBuxGoldTertiary else Color(0xFFF1F5F9))
                            .clickable { paymentType = PaymentType.ADVANCE_GIVEN }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Advance Given",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (paymentType == PaymentType.ADVANCE_GIVEN) Color.White else Color(0xFF475569)
                        )
                    }
                }

                // Amount Field
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount (₹) *") },
                    placeholder = { Text("e.g. 3500") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp)
                )

                // Date Field
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Payment Method Chips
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

                // Note Field
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Description (Optional)") },
                    placeholder = { Text("e.g. Salary for October") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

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
                    val pid = selectedPersonId
                    if (pid == null) {
                        errorMessage = "Please select a person."
                        return@Button
                    }
                    val amountPaise = FinancialMath.parseRupeesToPaise(amountInput)
                    if (amountPaise <= 0L) {
                        errorMessage = "Amount must be greater than zero."
                        return@Button
                    }
                    errorMessage = null
                    viewModel.recordPayment(
                        personId = pid,
                        amountPaise = amountPaise,
                        type = paymentType,
                        method = paymentMethod,
                        dateStr = dateStr,
                        note = note.trim().ifBlank { null },
                        onSuccess = { onDismiss() },
                        onError = { errorMessage = it }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
                enabled = selectedPersonId != null,
                modifier = Modifier.testTag("save_payment_button")
            ) {
                Text("Save Payment", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
