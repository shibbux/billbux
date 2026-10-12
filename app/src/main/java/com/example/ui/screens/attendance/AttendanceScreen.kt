package com.example.ui.screens.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.ui.BillBuxViewModel
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPaidLeave
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusUnpaidLeave
import com.example.util.FinancialMath
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AttendanceScreen(
    viewModel: BillBuxViewModel
) {
    val people by viewModel.activePeople.collectAsState()
    var selectedPersonId by remember { mutableStateOf<Long?>(null) }

    // If no person selected, select first active person
    val activePersonId = selectedPersonId ?: people.firstOrNull()?.id

    var currentYearMonth by remember {
        mutableStateOf(YearMonth.now(FinancialMath.KOLKATA_ZONE))
    }

    val periodStr = "${currentYearMonth.year}-${String.format("%02d", currentYearMonth.monthValue)}"

    val attendanceFlow = remember(activePersonId, periodStr) {
        if (activePersonId != null) {
            viewModel.repository.getAttendanceForPersonAndMonth(activePersonId, periodStr)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }
    val attendanceList by attendanceFlow.collectAsState(initial = emptyList())
    val attendanceMap = attendanceList.associateBy { it.dateStr }

    var showMarkDialogForDate by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Attendance Calendar",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )

        // Select Person Chips
        if (people.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(people) { p ->
                    val isSelected = p.id == activePersonId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) BillBuxGreenPrimary else Color.White)
                            .clickable { selectedPersonId = p.id }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${p.name} (${p.serviceType.displayName})",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF475569)
                        )
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "Please add a worker or vendor first to mark attendance.",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Month Selector Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentYearMonth = currentYearMonth.minusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = Color(0xFF0F172A)
                    )
                }

                Text(
                    text = "${currentYearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${currentYearMonth.year}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF0F172A)
                )

                IconButton(onClick = { currentYearMonth = currentYearMonth.plusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = Color(0xFF0F172A)
                    )
                }
            }
        }

        // Calendar Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Day Names Header
                val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    daysOfWeek.forEach { dayName ->
                        Text(
                            text = dayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Days Grid Calculation
                val firstDayOfMonth = currentYearMonth.atDay(1)
                val dayOfWeekOffset = firstDayOfMonth.dayOfWeek.value % 7 // 0 for Sunday
                val daysInMonth = currentYearMonth.lengthOfMonth()

                val totalCells = ((dayOfWeekOffset + daysInMonth + 6) / 7) * 7

                var cellIndex = 0
                while (cellIndex < totalCells) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        for (col in 0..6) {
                            val currentDay = cellIndex - dayOfWeekOffset + 1
                            if (currentDay in 1..daysInMonth) {
                                val dateStr = "${currentYearMonth.year}-${String.format("%02d", currentYearMonth.monthValue)}-${String.format("%02d", currentDay)}"
                                val attendance = attendanceMap[dateStr]
                                val isToday = dateStr == FinancialMath.getTodayDateStr()

                                CalendarDayCell(
                                    day = currentDay,
                                    attendance = attendance,
                                    isToday = isToday,
                                    onClick = {
                                        if (activePersonId != null) {
                                            showMarkDialogForDate = dateStr
                                        }
                                    }
                                )
                            } else {
                                Box(modifier = Modifier.size(36.dp))
                            }
                            cellIndex++
                        }
                    }
                }
            }
        }

        // Attendance Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            LegendItem(color = StatusPresent, label = "Present")
            LegendItem(color = StatusAbsent, label = "Absent")
            LegendItem(color = StatusPaidLeave, label = "Paid Leave")
            LegendItem(color = StatusUnpaidLeave, label = "Unpaid Leave")
        }

        // Monthly Summary Counters
        val presentCount = attendanceList.count { it.status == AttendanceStatus.PRESENT }
        val absentCount = attendanceList.count { it.status == AttendanceStatus.ABSENT }
        val paidCount = attendanceList.count { it.status == AttendanceStatus.PAID_LEAVE }
        val unpaidCount = attendanceList.count { it.status == AttendanceStatus.UNPAID_LEAVE }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Summary (${currentYearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CountPill(label = "Present", count = presentCount, color = StatusPresent)
                    CountPill(label = "Absent", count = absentCount, color = StatusAbsent)
                    CountPill(label = "Paid Leave", count = paidCount, color = StatusPaidLeave)
                    CountPill(label = "Unpaid Leave", count = unpaidCount, color = StatusUnpaidLeave)
                }
            }
        }

        // Mark Today Attendance Button
        Button(
            onClick = {
                if (activePersonId != null) {
                    showMarkDialogForDate = FinancialMath.getTodayDateStr()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("mark_attendance_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BillBuxGreenPrimary),
            enabled = activePersonId != null
        ) {
            Text(
                text = "Mark Attendance for Today",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Attendance Marking Dialog
    showMarkDialogForDate?.let { dateToMark ->
        val currentTargetId = activePersonId
        if (currentTargetId != null) {
            val person = people.find { it.id == currentTargetId }
            val existingAttendance = attendanceMap[dateToMark]

            MarkAttendanceDialog(
                personName = person?.name ?: "Worker",
                dateStr = dateToMark,
                currentStatus = existingAttendance?.status,
                onDismiss = { showMarkDialogForDate = null },
                onSelect = { status ->
                    viewModel.markAttendance(
                        personId = currentTargetId,
                        dateStr = dateToMark,
                        status = status
                    ) {
                        showMarkDialogForDate = null
                    }
                }
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    attendance: AttendanceEntity?,
    isToday: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isToday) Color(0xFFF1F5F9) else Color.Transparent)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$day",
            fontSize = 12.sp,
            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isToday) BillBuxGreenPrimary else Color(0xFF0F172A)
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (attendance != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        when (attendance.status) {
                            AttendanceStatus.PRESENT -> StatusPresent
                            AttendanceStatus.ABSENT -> StatusAbsent
                            AttendanceStatus.PAID_LEAVE -> StatusPaidLeave
                            AttendanceStatus.UNPAID_LEAVE -> StatusUnpaidLeave
                        }
                    )
            )
        } else {
            Spacer(modifier = Modifier.size(6.dp))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = Color(0xFF475569))
    }
}

@Composable
private fun CountPill(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 10.sp, color = Color(0xFF64748B))
    }
}

@Composable
private fun MarkAttendanceDialog(
    personName: String,
    dateStr: String,
    currentStatus: AttendanceStatus?,
    onDismiss: () -> Unit,
    onSelect: (AttendanceStatus) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Mark Attendance",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$personName • $dateStr",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                AttendanceStatus.values().forEach { status ->
                    val color = when (status) {
                        AttendanceStatus.PRESENT -> StatusPresent
                        AttendanceStatus.ABSENT -> StatusAbsent
                        AttendanceStatus.PAID_LEAVE -> StatusPaidLeave
                        AttendanceStatus.UNPAID_LEAVE -> StatusUnpaidLeave
                    }
                    val isSelected = currentStatus == status

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) color.copy(alpha = 0.15f) else Color(0xFFF8FAFC))
                            .clickable { onSelect(status) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = status.displayName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
