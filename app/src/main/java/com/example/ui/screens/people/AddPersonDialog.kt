package com.example.ui.screens.people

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.PersonEntity
import com.example.data.model.BillingType
import com.example.data.model.ServiceType
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.util.FinancialMath

@Composable
fun AddPersonDialog(
    initialPerson: PersonEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String?,
        serviceType: ServiceType,
        billingType: BillingType,
        baseRatePaise: Long,
        unit: String,
        paidLeavesAllowed: Int,
        isDailyPaidLeaveEligible: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialPerson?.name ?: "") }
    var phone by remember { mutableStateOf(initialPerson?.phone ?: "") }
    var serviceType by remember { mutableStateOf(initialPerson?.serviceType ?: ServiceType.MAID) }
    var billingType by remember { mutableStateOf(initialPerson?.billingType ?: BillingType.MONTHLY_SALARY) }
    var rateInput by remember {
        mutableStateOf(
            if (initialPerson != null) (initialPerson.baseRatePaise / 100.0).toString() else ""
        )
    }
    var unit by remember {
        mutableStateOf(
            initialPerson?.unit ?: when (billingType) {
                BillingType.MONTHLY_SALARY -> "month"
                BillingType.DAILY_RATE -> "day"
                BillingType.QUANTITY_BASED -> "litre"
            }
        )
    }
    var paidLeavesAllowed by remember {
        mutableStateOf((initialPerson?.paidLeavesAllowedPerMonth ?: 0).toString())
    }
    var isDailyPaidLeaveEligible by remember {
        mutableStateOf(initialPerson?.isDailyPaidLeaveEligible ?: false)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPerson != null) "Edit Worker / Service" else "Add New Worker / Service",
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
                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name *") },
                    placeholder = { Text("e.g. Ramesh Kumar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("person_name_input"),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(10.dp)
                )

                // Phone Field
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (Optional)") },
                    placeholder = { Text("e.g. +91 98765 43210") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("person_phone_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp)
                )

                // Service Type
                Text(
                    text = "Service Type",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ServiceType.values()) { st ->
                        val selected = serviceType == st
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                                .clickable {
                                    serviceType = st
                                    if (st == ServiceType.MILK_VENDOR) {
                                        billingType = BillingType.QUANTITY_BASED
                                        unit = "litre"
                                    } else if (st == ServiceType.NEWSPAPER) {
                                        billingType = BillingType.QUANTITY_BASED
                                        unit = "copy"
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = st.displayName,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }

                // Billing Method
                Text(
                    text = "Billing Method",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BillingType.values().forEach { bt ->
                        val selected = billingType == bt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                                .clickable {
                                    billingType = bt
                                    unit = when (bt) {
                                        BillingType.MONTHLY_SALARY -> "month"
                                        BillingType.DAILY_RATE -> "day"
                                        BillingType.QUANTITY_BASED -> if (serviceType == ServiceType.NEWSPAPER) "copy" else "litre"
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bt.displayName,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else Color(0xFF475569),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Rate Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { rateInput = it },
                        label = {
                            Text(
                                when (billingType) {
                                    BillingType.MONTHLY_SALARY -> "Monthly Salary (₹) *"
                                    BillingType.DAILY_RATE -> "Daily Rate (₹) *"
                                    BillingType.QUANTITY_BASED -> "Rate per Unit (₹) *"
                                }
                            )
                        },
                        placeholder = { Text("e.g. 10000") },
                        singleLine = true,
                        modifier = Modifier.weight(2f).testTag("person_rate_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Specific Options
                if (billingType == BillingType.MONTHLY_SALARY) {
                    OutlinedTextField(
                        value = paidLeavesAllowed,
                        onValueChange = { paidLeavesAllowed = it },
                        label = { Text("Allowed Paid Leaves / Month") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Text(
                        text = "Unpaid leave deductions will be calculated pro-rata on actual calendar days in the month.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                } else if (billingType == BillingType.DAILY_RATE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Paid Leave Eligible", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Count marked paid leave days as billable", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        Switch(
                            checked = isDailyPaidLeaveEligible,
                            onCheckedChange = { isDailyPaidLeaveEligible = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BillBuxGreenPrimary)
                        )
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
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        errorMessage = "Please enter worker name."
                        return@Button
                    }
                    val paise = FinancialMath.parseRupeesToPaise(rateInput)
                    if (paise <= 0L) {
                        errorMessage = "Please enter a valid rate greater than 0."
                        return@Button
                    }
                    val leaves = paidLeavesAllowed.toIntOrNull() ?: 0
                    errorMessage = null
                    onSave(
                        trimmedName,
                        phone.trim().ifBlank { null },
                        serviceType,
                        billingType,
                        paise,
                        unit.trim().ifBlank { "month" },
                        leaves,
                        isDailyPaidLeaveEligible
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
                modifier = Modifier.testTag("save_person_button")
            ) {
                Text("Save Worker", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
