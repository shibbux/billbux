package com.example.ui.screens.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BillBuxGreenPrimary
import com.example.ui.theme.BillBuxTealSecondary
import java.text.DecimalFormat

@Composable
fun HisabCalculatorDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }

    fun evaluate(expr: String): String {
        return try {
            val cleaned = expr.replace("×", "*").replace("÷", "/")
            if (cleaned.isBlank()) return "0"
            val tokens = tokenize(cleaned)
            val res = parseAndCompute(tokens)
            val df = DecimalFormat("#.##")
            df.format(res)
        } catch (e: Exception) {
            "Error"
        }
    }

    fun onButtonClick(text: String) {
        when (text) {
            "C" -> {
                expression = ""
                resultText = "0"
            }
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                    resultText = if (expression.isEmpty()) "0" else evaluate(expression)
                }
            }
            "=" -> {
                if (expression.isNotEmpty()) {
                    val res = evaluate(expression)
                    resultText = res
                    expression = res
                }
            }
            "+", "-", "×", "÷" -> {
                if (expression.isNotEmpty() && !"+-×÷".contains(expression.last())) {
                    expression += text
                } else if (expression.isEmpty() && text == "-") {
                    expression += text
                }
            }
            else -> {
                expression += text
                resultText = evaluate(expression)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE6F4EA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = BillBuxGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hisaab Calculator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Household staff & daily wage math",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF64748B)
                        )
                    }
                }

                // Calculator Display Screen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F4C3A))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = if (expression.isBlank()) "0" else expression,
                            color = Color(0xFFA7F3D0),
                            fontSize = 14.sp,
                            maxLines = 1,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "₹ $resultText",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Hisaab Result", resultText))
                                    Toast.makeText(context, "Copied ₹ $resultText", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Helpful Household Math Quick Chips
                Text("Quick Hisaab Shortcuts", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        ShortcutChip(label = "Daily Rate (÷30)") {
                            if (resultText != "0" && resultText != "Error") {
                                expression = "$resultText÷30"
                                resultText = evaluate(expression)
                            }
                        }
                    }
                    item {
                        ShortcutChip(label = "Daily Rate (÷31)") {
                            if (resultText != "0" && resultText != "Error") {
                                expression = "$resultText÷31"
                                resultText = evaluate(expression)
                            }
                        }
                    }
                    item {
                        ShortcutChip(label = "Milk (30 days × 1.5L)") {
                            expression = "30×1.5×60"
                            resultText = evaluate(expression)
                        }
                    }
                    item {
                        ShortcutChip(label = "Advance 50%") {
                            if (resultText != "0" && resultText != "Error") {
                                expression = "$resultText÷2"
                                resultText = evaluate(expression)
                            }
                        }
                    }
                }

                // Keypad Grid
                val rows = listOf(
                    listOf("C", "÷", "×", "⌫"),
                    listOf("7", "8", "9", "-"),
                    listOf("4", "5", "6", "+"),
                    listOf("1", "2", "3", "="),
                    listOf("0", "00", ".", "=")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            row.forEach { key ->
                                val isOperator = key in listOf("÷", "×", "-", "+")
                                val isEquals = key == "="
                                val isClear = key == "C" || key == "⌫"

                                val bgColor = when {
                                    isEquals -> BillBuxGreenPrimary
                                    isOperator -> Color(0xFFCCFBF1)
                                    isClear -> Color(0xFFFEE2E2)
                                    else -> Color(0xFFF1F5F9)
                                }
                                val textColor = when {
                                    isEquals -> Color.White
                                    isOperator -> Color(0xFF0F4C3A)
                                    isClear -> Color(0xFFB91C1C)
                                    else -> Color(0xFF0F172A)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bgColor)
                                        .clickable { onButtonClick(key) }
                                        .testTag("calc_key_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "⌫") {
                                        Icon(
                                            imageVector = Icons.Default.Backspace,
                                            contentDescription = "Backspace",
                                            tint = textColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            fontSize = if (isOperator || isEquals) 18.sp else 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEFF6FF))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF2563EB),
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Simple arithmetic parser
private fun tokenize(expr: String): List<String> {
    val tokens = mutableListOf<String>()
    var current = ""
    for (ch in expr) {
        if (ch in "+-*/") {
            if (current.isNotEmpty()) {
                tokens.add(current)
                current = ""
            }
            tokens.add(ch.toString())
        } else if (ch.isDigit() || ch == '.') {
            current += ch
        }
    }
    if (current.isNotEmpty()) tokens.add(current)
    return tokens
}

private fun parseAndCompute(tokens: List<String>): Double {
    if (tokens.isEmpty()) return 0.0
    // Handle * and / first
    val intermediate = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        val t = tokens[i]
        if (t == "*" || t == "/") {
            val prev = intermediate.removeAt(intermediate.size - 1).toDoubleOrNull() ?: 0.0
            val next = tokens.getOrNull(i + 1)?.toDoubleOrNull() ?: 1.0
            val res = if (t == "*") prev * next else if (next != 0.0) prev / next else 0.0
            intermediate.add(res.toString())
            i += 2
        } else {
            intermediate.add(t)
            i++
        }
    }

    // Handle + and -
    var result = intermediate.firstOrNull()?.toDoubleOrNull() ?: 0.0
    var j = 1
    while (j < intermediate.size) {
        val op = intermediate[j]
        val next = intermediate.getOrNull(j + 1)?.toDoubleOrNull() ?: 0.0
        if (op == "+") result += next
        if (op == "-") result -= next
        j += 2
    }
    return result
}
