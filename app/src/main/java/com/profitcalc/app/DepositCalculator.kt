package com.profitcalc.app

data class MonthlyResult(
    val month: Int,
    val interestEarned: Double,
    val totalAmount: Double
)

data class DepositSummary(
    val monthlyResults: List<MonthlyResult>,
    val totalProfit: Double,
    val finalAmount: Double
)

fun calculateDeposit(
    initialAmount: Double,
    annualRatePercent: Double,
    months: Int,
    refinancing: Boolean,
    monthlyAddition: Double = 0.0
): DepositSummary {
    if (initialAmount <= 0 || annualRatePercent <= 0 || months <= 0) {
        return DepositSummary(emptyList(), 0.0, initialAmount)
    }

    val monthlyRate = annualRatePercent / 12.0 / 100.0
    var balance = initialAmount
    var totalProfit = 0.0
    val results = mutableListOf<MonthlyResult>()

    for (month in 1..months) {
        if (month > 1) {
            balance += monthlyAddition
        }

        val interest = if (refinancing) {
            balance * monthlyRate
        } else {
            initialAmount * monthlyRate
        }

        balance += interest
        totalProfit += interest
        results.add(MonthlyResult(month, interest, balance))
    }

    return DepositSummary(results, totalProfit, balance)
}
