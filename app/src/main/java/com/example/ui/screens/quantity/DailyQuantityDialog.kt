package com.example.ui.screens.quantity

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.model.BillingType
import com.example.ui.BillBuxViewModel
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.util.FinancialMath

@Composable
fun DailyQuantityDialog(
    viewModel: BillBuxViewModel,
    onDismiss: () -> Unit
) {
    val people by viewModel.activePeople.collectAsState()
    val quantityVendors = people.filter { it.billingType == BillingType.QUANTITY_BASED }

    var selectedVendorId by remember {
        mutableStateOf(quantityVendors.firstOrNull()?.id ?: people.firstOrNull()?.id)
    }
    val selectedVendor = people.find { it.id == selectedVendorId }

    var quantityInput by remember { mutableStateOf("1.0") }
    var isSkipped by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf(FinancialMath.getTodayDateStr()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val ratePaise = selectedVendor?.baseRatePaise ?: 0L
    val qtyMilli = if (isSkipped) 0L else FinancialMath.parseQuantityToMilli(quantityInput)
    val calculatedAmount = if (isSkipped) 0L else FinancialMath.calculateQuantityAmount(qtyMilli, ratePaise)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Daily Quantity Entry",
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
                        text = "Please add a vendor first before recording daily bills.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                    return@Column
                }

                // Vendor Chips
                Text("Select Vendor", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF334155))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(people) { v ->
                        val isSelected = v.id == selectedVendorId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                                .clickable { selectedVendorId = v.id }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = v.name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }

                if (selectedVendor != null) {
                    Text(
                        text = "Rate Snapshot: ${FinancialMath.formatRupees(selectedVendor.baseRatePaise)} / ${selectedVendor.unit}",
                        fontSize = 12.sp,
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Date Field
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Skipped Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Skipped Delivery", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("No delivery or service unavailable", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Switch(
                        checked = isSkipped,
                        onCheckedChange = { isSkipped = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = BillBuxGreenPrimary)
                    )
                }

                if (!isSkipped) {
                    // Quantity Input
                    OutlinedTextField(
                        value = quantityInput,
                        onValueChange = { quantityInput = it },
                        label = { Text("Quantity (${selectedVendor?.unit ?: "unit"})") },
                        placeholder = { Text("e.g. 1.5") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quantity_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Quick Chips (+0.5, +1, +2, +5)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("0.5", "1.0", "1.5", "2.0", "5.0").forEach { qVal ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFEFF6FF))
                                    .clickable { quantityInput = qVal }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$qVal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2563EB)
                                )
                            }
                        }
                    }

                    // Calculated Total Amount Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Bill Amount",
                                color = Color(0xFF064E3B),
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                            Text(
                                text = FinancialMath.formatRupees(calculatedAmount, showDecimal = true),
                                color = Color(0xFF064E3B),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }
                    }
                }

                // Note Field
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Extra milk for guests") },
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
                    val vid = selectedVendorId
                    if (vid == null) {
                        errorMessage = "Please select a vendor."
                        return@Button
                    }
                    if (!isSkipped && qtyMilli <= 0L) {
                        errorMessage = "Quantity must be greater than zero."
                        return@Button
                    }
                    errorMessage = null
                    viewModel.recordQuantityEntry(
                        personId = vid,
                        dateStr = dateStr,
                        qtyMilli = qtyMilli,
                        ratePaise = ratePaise,
                        isSkipped = isSkipped,
                        note = note.trim().ifBlank { null },
                        onSuccess = { onDismiss() },
                        onError = { errorMessage = it }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
                enabled = selectedVendorId != null,
                modifier = Modifier.testTag("save_quantity_button")
            ) {
                Text("Save Entry", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
