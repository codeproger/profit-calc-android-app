package com.profitcalc.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.profitcalc.app.DepositSummary
import com.profitcalc.app.MonthlyResult
import com.profitcalc.app.calculateDeposit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositScreen() {
    var depositAmount by remember { mutableStateOf("") }
    var annualRate by remember { mutableStateOf("") }
    var months by remember { mutableStateOf("") }
    var monthlyAddition by remember { mutableStateOf("") }
    var refinancing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DepositSummary?>(null) }
    var hasError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Калькулятор вклада") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InputCard(
                depositAmount = depositAmount,
                onDepositAmountChange = { depositAmount = it },
                annualRate = annualRate,
                onAnnualRateChange = { annualRate = it },
                months = months,
                onMonthsChange = { months = it },
                monthlyAddition = monthlyAddition,
                onMonthlyAdditionChange = { monthlyAddition = it },
                refinancing = refinancing,
                onRefinancingChange = { refinancing = it },
                hasError = hasError,
                onCalculate = {
                    val amount = depositAmount.toDoubleOrNull()
                    val rate = annualRate.toDoubleOrNull()
                    val monthCount = months.toIntOrNull()

                    if (amount == null || rate == null || monthCount == null ||
                        amount <= 0 || rate <= 0 || monthCount <= 0
                    ) {
                        hasError = true
                        result = null
                    } else {
                        hasError = false
                        val addition = monthlyAddition.toDoubleOrNull() ?: 0.0
                        result = calculateDeposit(amount, rate, monthCount, refinancing, addition)
                    }
                }
            )

            result?.let { summary ->
                SummaryCard(summary)
                ResultsTable(summary.monthlyResults)
            }
        }
    }
}

@Composable
private fun InputCard(
    depositAmount: String,
    onDepositAmountChange: (String) -> Unit,
    annualRate: String,
    onAnnualRateChange: (String) -> Unit,
    months: String,
    onMonthsChange: (String) -> Unit,
    monthlyAddition: String,
    onMonthlyAdditionChange: (String) -> Unit,
    refinancing: Boolean,
    onRefinancingChange: (Boolean) -> Unit,
    hasError: Boolean,
    onCalculate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Параметры вклада",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = depositAmount,
                onValueChange = onDepositAmountChange,
                label = { Text("Сумма вклада") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = hasError && depositAmount.toDoubleOrNull() == null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = annualRate,
                onValueChange = onAnnualRateChange,
                label = { Text("Годовая ставка (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = hasError && annualRate.toDoubleOrNull() == null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = months,
                onValueChange = onMonthsChange,
                label = { Text("Количество месяцев") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = hasError && months.toIntOrNull() == null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = monthlyAddition,
                onValueChange = onMonthlyAdditionChange,
                label = { Text("Ежемесячное пополнение") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = refinancing,
                    onCheckedChange = onRefinancingChange
                )
                Text(
                    text = "Капитализация процентов (рефинансирование)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onCalculate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Рассчитать")
            }

            if (hasError) {
                Text(
                    text = "Заполните корректно обязательные поля",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: DepositSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Итоги",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Общий доход:")
                Text(
                    text = formatAmount(summary.totalProfit),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Итоговая сумма:")
                Text(
                    text = formatAmount(summary.finalAmount),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ResultsTable(results: List<MonthlyResult>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Помесячная таблица",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            TableRow(
                month = "Месяц",
                interest = "Проценты",
                total = "Сумма",
                isHeader = true
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            results.forEach { row ->
                TableRow(
                    month = row.month.toString(),
                    interest = formatAmount(row.interestEarned),
                    total = formatAmount(row.totalAmount)
                )
            }
        }
    }
}

@Composable
private fun TableRow(
    month: String,
    interest: String,
    total: String,
    isHeader: Boolean = false
) {
    val fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal
    val style = if (isHeader) {
        MaterialTheme.typography.bodyMedium
    } else {
        MaterialTheme.typography.bodySmall
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = month,
            modifier = Modifier.weight(0.8f),
            fontWeight = fontWeight,
            style = style
        )
        Text(
            text = interest,
            modifier = Modifier.weight(1.2f),
            fontWeight = fontWeight,
            style = style
        )
        Text(
            text = total,
            modifier = Modifier.weight(1.2f),
            fontWeight = fontWeight,
            style = style
        )
    }
}

private fun formatAmount(value: Double): String {
    return String.format("%,.2f", value)
}
