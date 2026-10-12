package com.example.ui.screens.people

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.PersonEntity
import com.example.data.model.BillingType
import com.example.data.model.ServiceType
import com.example.ui.theme.BillBuxGoldTertiary
import com.example.ui.theme.BillBuxGreenDark
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.ui.theme.BillBuxTealSecondary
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
        isDailyPaidLeaveEligible: Boolean,
        startDate: String,
        paymentDueDayOfMonth: Int,
        initialAdvancePaise: Long
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialPerson?.name ?: "") }
    var phone by remember { mutableStateOf(initialPerson?.phone ?: "") }
    var serviceType by remember { mutableStateOf(initialPerson?.serviceType ?: ServiceType.MAID) }
    var billingType by remember { mutableStateOf(initialPerson?.billingType ?: BillingType.MONTHLY_SALARY) }
    var rateInput by remember {
        mutableStateOf(
            if (initialPerson != null) (initialPerson.baseRatePaise / 100.0).toString().removeSuffix(".0") else ""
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

    // Joining Date (Kab se join kiya hai?)
    val todayDateStr = FinancialMath.getTodayDateStr()
    val thisMonthStart = "${FinancialMath.getCurrentPeriodStr()}-01"
    val lastMonthStart = "${FinancialMath.getPreviousMonthPeriodStr()}-01"
    var startDate by remember { mutableStateOf(initialPerson?.startDate ?: todayDateStr) }
    var showCustomDateInput by remember {
        mutableStateOf(
            initialPerson?.startDate != null &&
            initialPerson.startDate != todayDateStr &&
            initialPerson.startDate != thisMonthStart &&
            initialPerson.startDate != lastMonthStart
        )
    }

    // Payment Due Date (Har mahine kis tareekh ko payment deni hai?)
    var paymentDueDay by remember {
        mutableStateOf((initialPerson?.paymentDueDayOfMonth ?: 1).toString())
    }

    // Initial Advance (Pehle se diya gaya advance / balance)
    var initialAdvanceInput by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Service category emojis & descriptions
    val serviceIcons: Map<ServiceType, String> = mapOf(
        ServiceType.MAID to "🧹",
        ServiceType.COOK to "👨‍🍳",
        ServiceType.DRIVER to "🚗",
        ServiceType.HELPER to "🤝",
        ServiceType.CAR_WASHER to "🚘",
        ServiceType.GARDENER to "🌿",
        ServiceType.MILK_VENDOR to "🥛",
        ServiceType.NEWSPAPER to "📰",
        ServiceType.OTHER to "👤"
    )

    // Calculate upcoming payment date
    val dueDayInt = paymentDueDay.toIntOrNull()?.coerceIn(1, 31) ?: 1
    val nextPayLocalDate = FinancialMath.calculateNextPaymentDate(dueDayInt)
    val nextPayFriendlyStr = FinancialMath.formatFriendlyDate(nextPayLocalDate)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD1FAE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = null,
                            tint = BillBuxGreenPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (initialPerson != null) "Edit Worker / Service" else "Add New Worker / Service",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Household staff aur service hisaab",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // 1. Worker Name & Phone
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Worker / Service Name *") },
                    placeholder = { Text("e.g. Ramesh Kumar, Sunita Didi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("person_name_input"),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BillBuxGreenPrimary,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (Optional)") },
                    placeholder = { Text("e.g. 9876543210") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("person_phone_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BillBuxGreenPrimary,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )

                // 2. Service Category Picker
                Column {
                    Text(
                        text = "Work / Service Type (Kaam kya karte hain?)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ServiceType.values()) { st ->
                            val selected = serviceType == st
                            val icon = serviceIcons[st] ?: "👤"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) BillBuxGreenPrimary else Color(0xFFF1F5F9))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) BillBuxGreenDark else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        serviceType = st
                                        if (st == ServiceType.MILK_VENDOR) {
                                            billingType = BillingType.QUANTITY_BASED
                                            unit = "litre"
                                            if (rateInput.isBlank()) rateInput = "60"
                                        } else if (st == ServiceType.NEWSPAPER) {
                                            billingType = BillingType.QUANTITY_BASED
                                            unit = "copy"
                                            if (rateInput.isBlank()) rateInput = "5"
                                        } else if (billingType == BillingType.QUANTITY_BASED) {
                                            billingType = BillingType.MONTHLY_SALARY
                                            unit = "month"
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = icon, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = st.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Billing Method & Rate
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Billing Method & Rate (Hisaab ka Tareeka)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BillingType.values().forEach { bt ->
                                val selected = billingType == bt
                                val label = when (bt) {
                                    BillingType.MONTHLY_SALARY -> "Monthly"
                                    BillingType.DAILY_RATE -> "Daily Wage"
                                    BillingType.QUANTITY_BASED -> "Per Unit"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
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
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else Color(0xFF475569),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                placeholder = { Text("e.g. 5000") },
                                singleLine = true,
                                modifier = Modifier.weight(2f).testTag("person_rate_input"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BillBuxGreenPrimary
                                )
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

                        // Quick rate chips
                        val suggestedRates = when (billingType) {
                            BillingType.MONTHLY_SALARY -> listOf("2500", "3500", "5000", "8000", "10000", "15000")
                            BillingType.DAILY_RATE -> listOf("300", "400", "500", "600", "800")
                            BillingType.QUANTITY_BASED -> listOf("55", "60", "66", "70", "80")
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(suggestedRates) { rateStr ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                                        .clickable { rateInput = rateStr }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "₹$rateStr", fontSize = 11.sp, color = Color(0xFF334155))
                                }
                            }
                        }
                    }
                }

                // 4. Joining Date Section — CRITICAL USER REQUIREMENT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✨ Kab join kiya? (Joining Date) *",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF14532D)
                            )
                        }
                        Text(
                            text = "Attendance aur hisaab is tareekh se shuru hoga:",
                            fontSize = 11.sp,
                            color = Color(0xFF166534)
                        )

                        // Quick Joining Date Choices (Spacious Chips)
                        val isToday = startDate == todayDateStr && !showCustomDateInput
                        val isMonthStart = startDate == thisMonthStart && !showCustomDateInput
                        val isLastMonth = startDate == lastMonthStart && !showCustomDateInput

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isToday) BillBuxGreenPrimary else Color.White)
                                        .border(
                                            1.dp,
                                            if (isToday) BillBuxGreenDark else Color(0xFFCBD5E1),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            startDate = todayDateStr
                                            showCustomDateInput = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✨ Aaj (Today)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isToday) Color.White else Color(0xFF1F2937),
                                        maxLines = 1
                                    )
                                }
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isMonthStart) BillBuxGreenPrimary else Color.White)
                                        .border(
                                            1.dp,
                                            if (isMonthStart) BillBuxGreenDark else Color(0xFFCBD5E1),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            startDate = thisMonthStart
                                            showCustomDateInput = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "📅 1st of Month",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMonthStart) Color.White else Color(0xFF1F2937),
                                        maxLines = 1
                                    )
                                }
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isLastMonth) BillBuxGreenPrimary else Color.White)
                                        .border(
                                            1.dp,
                                            if (isLastMonth) BillBuxGreenDark else Color(0xFFCBD5E1),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            startDate = lastMonthStart
                                            showCustomDateInput = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "⏪ Pichla Mahina",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLastMonth) Color.White else Color(0xFF1F2937),
                                        maxLines = 1
                                    )
                                }
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (showCustomDateInput) BillBuxGreenPrimary else Color.White)
                                        .border(
                                            1.dp,
                                            if (showCustomDateInput) BillBuxGreenDark else Color(0xFFCBD5E1),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            showCustomDateInput = !showCustomDateInput
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✏️ Other Date",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (showCustomDateInput) Color.White else Color(0xFF1F2937),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Selected Date Confirmation Pill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Joined: ${FinancialMath.formatFriendlyDateStr(startDate)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (showCustomDateInput) "Hide" else "Custom",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BillBuxGreenDark,
                                    modifier = Modifier.clickable { showCustomDateInput = !showCustomDateInput }
                                )
                            }
                        }

                        if (showCustomDateInput) {
                            OutlinedTextField(
                                value = startDate,
                                onValueChange = { startDate = it },
                                label = { Text("Joining Date (YYYY-MM-DD)") },
                                placeholder = { Text("e.g. 2026-08-15") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("joining_date_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BillBuxGreenPrimary
                                )
                            )
                        }
                    }
                }

                // 5. Payment Due Date Section — CRITICAL USER REQUIREMENT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "💰 Har mahine kis din payment deni hai? *",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E3A8A)
                            )
                        }
                        Text(
                            text = "Monthly salary ya bill kis din clear karna hota hai?",
                            fontSize = 11.sp,
                            color = Color(0xFF2563EB)
                        )

                        // Quick Day Chips (LazyRow prevents overflow)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val dayOptions = listOf(
                                "1" to "1st",
                                "5" to "5th",
                                "7" to "7th",
                                "10" to "10th",
                                "15" to "15th",
                                "30" to "End (30th)"
                            )
                            items(dayOptions) { (dayStr, label) ->
                                val isSelected = paymentDueDay == dayStr
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF1D4ED8) else Color.White)
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF1E40AF) else Color(0xFFBFDBFE),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { paymentDueDay = dayStr }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF1E3A8A),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Day of Month Custom Field
                        OutlinedTextField(
                            value = paymentDueDay,
                            onValueChange = {
                                val num = it.filter { ch -> ch.isDigit() }
                                if (num.isEmpty() || (num.toIntOrNull() in 1..31)) {
                                    paymentDueDay = num
                                }
                            },
                            label = { Text("Pay Day of Month (1 - 31)") },
                            placeholder = { Text("e.g. 5") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("payment_due_day_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1D4ED8)
                            )
                        )

                        // Dynamic Upcoming Payment Date Highlight Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFDBEAFE))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "📅 Agli Payment: $nextPayFriendlyStr",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D4ED8),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "💡 Har mahine ki ${dueDayInt} tareekh ko settlement reminder aayega.",
                                    fontSize = 10.sp,
                                    color = Color(0xFF1E40AF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 6. User-friendly Smart Feature: Opening Advance (Optional)
                if (initialPerson == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🤝 Pehle se koi advance diya hai? (Optional)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF92400E)
                            )
                            Text(
                                text = "Agar joining ke waqt koi advance diya hai toh yahan enter karein, app automatically record kar lega.",
                                fontSize = 11.sp,
                                color = Color(0xFFB45309)
                            )
                            OutlinedTextField(
                                value = initialAdvanceInput,
                                onValueChange = { initialAdvanceInput = it },
                                label = { Text("Opening Advance Given (₹)") },
                                placeholder = { Text("e.g. 1000") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFD97706)
                                )
                            )
                        }
                    }
                }

                // 7. Policy Options based on billing
                if (billingType == BillingType.MONTHLY_SALARY) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🏖️ Mahine me kitni chhuttiyan allowed hain? (Paid Leaves)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF334155)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("0", "1", "2", "4").forEach { count ->
                                    val isSelected = paidLeavesAllowed == count
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) BillBuxGreenPrimary else Color.White)
                                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                                            .clickable { paidLeavesAllowed = count }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$count din",
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else Color(0xFF334155)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Allowed leaves ke baad unpaid leave par actual calendar days ke according salary katega.",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                } else if (billingType == BillingType.DAILY_RATE) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Paid Leave Eligible", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Chhutti ke din ka bhi hisaab judega", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        Switch(
                            checked = isDailyPaidLeaveEligible,
                            onCheckedChange = { isDailyPaidLeaveEligible = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = BillBuxGreenPrimary)
                        )
                    }
                }

                // Error Display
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
                    val dueDay = paymentDueDay.toIntOrNull()?.coerceIn(1, 31) ?: 1
                    val advancePaise = FinancialMath.parseRupeesToPaise(initialAdvanceInput)

                    errorMessage = null
                    onSave(
                        trimmedName,
                        phone.trim().ifBlank { null },
                        serviceType,
                        billingType,
                        paise,
                        unit.trim().ifBlank { "month" },
                        leaves,
                        isDailyPaidLeaveEligible,
                        startDate.trim().ifBlank { todayDateStr },
                        dueDay,
                        advancePaise
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
                modifier = Modifier.testTag("save_person_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (initialPerson != null) "Update Worker" else "Save Worker",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
