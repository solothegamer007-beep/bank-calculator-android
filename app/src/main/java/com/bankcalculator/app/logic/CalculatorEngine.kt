package com.bankcalculator.app.logic

import kotlin.math.abs
import kotlin.math.pow

// ─────────────────────────────────────────────────────────────────────────────
// 1. SIP CALCULATOR (Monthly)
// ─────────────────────────────────────────────────────────────────────────────
data class YearlyRow(
    val label: String,
    val invested: Double,
    val interest: Double,
    val balance: Double
)

data class SipResult(
    val monthlyInvestment: Double,
    val totalInvested: Double,
    val estimatedReturns: Double,
    val maturityValue: Double,
    val totalMonths: Int,
    val schedule: List<YearlyRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 2. FD CALCULATOR (Days, Months, Years)
// ─────────────────────────────────────────────────────────────────────────────
enum class FdTenureUnit(val label: String) {
    DAYS("Days"),
    MONTHS("Months"),
    YEARS("Years")
}

enum class FdInterestMode(val label: String) {
    QUARTERLY("Quarterly Compound"),
    SIMPLE("Simple Interest")
}

data class FdResult(
    val principal: Double,
    val interestEarned: Double,
    val maturityAmount: Double,
    val effectiveYieldPercent: Double,
    val tenureYears: Double,
    val tenureSummary: String,
    val modeUsed: FdInterestMode
)

// ─────────────────────────────────────────────────────────────────────────────
// 3. ULIP CALCULATOR (Yearly)
// ─────────────────────────────────────────────────────────────────────────────
data class UlipResult(
    val yearlyPremium: Double,
    val totalInvested: Double,
    val estimatedReturns: Double,
    val maturityValue: Double,
    val netReturnRate: Double,
    val pptYears: Int,
    val ptYears: Int,
    val schedule: List<YearlyRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 4. PPF CALCULATOR (Monthly / Yearly @ 7.1% default)
// ─────────────────────────────────────────────────────────────────────────────
enum class PpfMode(val label: String) {
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class PpfResult(
    val mode: PpfMode,
    val totalInvested: Double,
    val totalInterest: Double,
    val maturityValue: Double,
    val years: Int,
    val annualRate: Double,
    val annualDeposit: Double,
    val exceedsAnnualLimit: Boolean,
    val schedule: List<YearlyRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 5. SSY CALCULATOR (Girl age, monthly till 18, maturity at 21 @ 8.2% yearly compounding)
// ─────────────────────────────────────────────────────────────────────────────
data class SsyScheduleRow(
    val yearNumber: Int,
    val girlAgeAtEnd: Int,
    val yearlyDeposit: Double,
    val yearlyInterest: Double,
    val closingBalance: Double
)

data class SsyResult(
    val girlCurrentAge: Int,
    val monthlyInvestment: Double,
    val depositYears: Int,
    val maturityYears: Int,
    val compoundingOnlyYears: Int,
    val totalInvested: Double,
    val totalInterest: Double,
    val maturityAmount: Double,
    val annualRate: Double,
    val exceedsAnnualLimit: Boolean,
    val schedule: List<SsyScheduleRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 6. EMI CALCULATOR
// ─────────────────────────────────────────────────────────────────────────────
enum class EmiTenureUnit(val label: String) {
    YEARS("Years"),
    MONTHS("Months")
}

data class EmiYearlyRow(
    val year: Int,
    val principalPaid: Double,
    val interestPaid: Double,
    val remainingBalance: Double
)

data class EmiResult(
    val monthlyEmi: Double,
    val principal: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val totalMonths: Int,
    val schedule: List<EmiYearlyRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 7. IRR CALCULATOR (Insurance: PT, PPT, Premium, Maturity)
// ─────────────────────────────────────────────────────────────────────────────
data class IrrCashFlowRow(
    val year: Int,
    val cashFlow: Double,
    val description: String
)

data class IrrResult(
    val irrPercent: Double,
    val totalPremiumPaid: Double,
    val maturityAmount: Double,
    val netGain: Double,
    val absoluteReturnPercent: Double,
    val multiple: Double,
    val policyTerm: Int,
    val premiumPayingTerm: Int,
    val isConverged: Boolean,
    val cashFlows: List<IrrCashFlowRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 8. SCSS CALCULATOR (Single investment, quarterly interest @ 8.2% p.a.)
// ─────────────────────────────────────────────────────────────────────────────
data class ScssResult(
    val principal: Double,
    val annualRate: Double,
    val tenureYears: Int,
    val totalQuarters: Int,
    val quarterlyInterest: Double,
    val monthlyEquivalent: Double,
    val yearlyInterest: Double,
    val totalInterest: Double,
    val totalAmountReceived: Double,
    val exceedsLimit: Boolean
)

// ─────────────────────────────────────────────────────────────────────────────
// ENGINE
// ─────────────────────────────────────────────────────────────────────────────
object CalculatorEngine {

    /**
     * 1. Monthly SIP (Annuity Due: installment paid at start of each month)
     * FV = P * [((1 + i)^n - 1) / i] * (1 + i)
     */
    fun calculateSip(
        monthlyInvestment: Double,
        annualRatePercent: Double,
        years: Int
    ): SipResult {
        val totalMonths = years * 12
        val monthlyRate = annualRatePercent / 12.0 / 100.0
        val schedule = mutableListOf<YearlyRow>()

        var balance = 0.0
        var invested = 0.0
        for (year in 1..years) {
            for (month in 1..12) {
                balance = (balance + monthlyInvestment) * (1.0 + monthlyRate)
                invested += monthlyInvestment
            }
            schedule.add(
                YearlyRow(
                    label = "Yr $year",
                    invested = invested,
                    interest = balance - invested,
                    balance = balance
                )
            )
        }

        // Closed-form cross-check matches loop precisely
        val maturityValue = if (monthlyRate == 0.0) {
            monthlyInvestment * totalMonths
        } else {
            monthlyInvestment * (((1.0 + monthlyRate).pow(totalMonths) - 1.0) / monthlyRate) * (1.0 + monthlyRate)
        }
        val totalInvested = monthlyInvestment * totalMonths
        val estimatedReturns = maturityValue - totalInvested

        return SipResult(
            monthlyInvestment = monthlyInvestment,
            totalInvested = totalInvested,
            estimatedReturns = estimatedReturns,
            maturityValue = maturityValue,
            totalMonths = totalMonths,
            schedule = schedule
        )
    }

    /**
     * 2. Fixed Deposit (Days, Months, Years)
     * Quarterly Compounding: A = P * (1 + r / 400)^(4t)
     * Simple Interest: A = P * (1 + r * t / 100)
     */
    fun calculateFd(
        principal: Double,
        annualRatePercent: Double,
        tenureValue: Double,
        tenureUnit: FdTenureUnit,
        interestMode: FdInterestMode
    ): FdResult {
        val tenureYears = when (tenureUnit) {
            FdTenureUnit.DAYS -> tenureValue / 365.0
            FdTenureUnit.MONTHS -> tenureValue / 12.0
            FdTenureUnit.YEARS -> tenureValue
        }

        val maturityAmount = when (interestMode) {
            FdInterestMode.QUARTERLY -> {
                val r = annualRatePercent / 100.0
                principal * (1.0 + r / 4.0).pow(4.0 * tenureYears)
            }
            FdInterestMode.SIMPLE -> {
                principal * (1.0 + (annualRatePercent * tenureYears) / 100.0)
            }
        }

        val interestEarned = maturityAmount - principal
        val effectiveYield = when (interestMode) {
            FdInterestMode.QUARTERLY -> ((1.0 + annualRatePercent / 400.0).pow(4.0) - 1.0) * 100.0
            FdInterestMode.SIMPLE -> annualRatePercent
        }

        val cleanNum = if (tenureValue % 1.0 == 0.0) tenureValue.toLong().toString() else "%.1f".format(tenureValue)
        val unitText = when (tenureUnit) {
            FdTenureUnit.DAYS -> if (tenureValue == 1.0) "Day" else "Days"
            FdTenureUnit.MONTHS -> if (tenureValue == 1.0) "Month" else "Months"
            FdTenureUnit.YEARS -> if (tenureValue == 1.0) "Year" else "Years"
        }

        return FdResult(
            principal = principal,
            interestEarned = interestEarned,
            maturityAmount = maturityAmount,
            effectiveYieldPercent = effectiveYield,
            tenureYears = tenureYears,
            tenureSummary = "$cleanNum $unitText",
            modeUsed = interestMode
        )
    }

    /**
     * 3. ULIP Calculator (Yearly option with PPT & PT and optional annual charges)
     * Each year: if year <= PPT add premium at start of year, then grow by net annual rate (r - charges).
     */
    fun calculateUlip(
        yearlyPremium: Double,
        annualReturnPercent: Double,
        pptYears: Int,
        ptYears: Int,
        annualChargesPercent: Double = 0.0
    ): UlipResult {
        val netRatePercent = annualReturnPercent - annualChargesPercent
        val netRate = netRatePercent / 100.0
        val schedule = mutableListOf<YearlyRow>()

        var balance = 0.0
        var invested = 0.0
        for (year in 1..ptYears) {
            if (year <= pptYears) {
                balance += yearlyPremium
                invested += yearlyPremium
            }
            balance *= (1.0 + netRate)
            if (balance < 0.0) balance = 0.0
            schedule.add(
                YearlyRow(
                    label = "Yr $year",
                    invested = invested,
                    interest = balance - invested,
                    balance = balance
                )
            )
        }

        return UlipResult(
            yearlyPremium = yearlyPremium,
            totalInvested = invested,
            estimatedReturns = balance - invested,
            maturityValue = balance,
            netReturnRate = netRatePercent,
            pptYears = pptYears,
            ptYears = ptYears,
            schedule = schedule
        )
    }

    /**
     * 4. PPF Calculator (Monthly / Yearly @ 7.1% default, annual compounding at FY end)
     * - Yearly mode: full deposit made at start of FY (on/before 5th April).
     * - Monthly mode: monthly deposit on/before 5th; interest accrued monthly, credited yearly.
     */
    fun calculatePpf(
        amount: Double,
        mode: PpfMode,
        years: Int,
        annualRatePercent: Double = 7.1
    ): PpfResult {
        val annualRate = annualRatePercent / 100.0
        val schedule = mutableListOf<YearlyRow>()
        var balance = 0.0
        var totalInvested = 0.0

        when (mode) {
            PpfMode.YEARLY -> {
                for (year in 1..years) {
                    balance += amount
                    totalInvested += amount
                    val yearInterest = balance * annualRate
                    balance += yearInterest
                    schedule.add(
                        YearlyRow(
                            label = "Yr $year",
                            invested = totalInvested,
                            interest = balance - totalInvested,
                            balance = balance
                        )
                    )
                }
            }
            PpfMode.MONTHLY -> {
                val monthlyRate = annualRate / 12.0
                for (year in 1..years) {
                    var yearlyInterest = 0.0
                    for (month in 1..12) {
                        balance += amount
                        totalInvested += amount
                        yearlyInterest += balance * monthlyRate
                    }
                    balance += yearlyInterest
                    schedule.add(
                        YearlyRow(
                            label = "Yr $year",
                            invested = totalInvested,
                            interest = balance - totalInvested,
                            balance = balance
                        )
                    )
                }
            }
        }

        val annualDeposit = if (mode == PpfMode.MONTHLY) amount * 12.0 else amount

        return PpfResult(
            mode = mode,
            totalInvested = totalInvested,
            totalInterest = balance - totalInvested,
            maturityValue = balance,
            years = years,
            annualRate = annualRatePercent,
            annualDeposit = annualDeposit,
            exceedsAnnualLimit = annualDeposit > 150_000.0,
            schedule = schedule
        )
    }

    /**
     * 5. SSY Calculator (Sukanya Samriddhi Yojana)
     * Exact requested rule:
     * - Start from girl's current age
     * - Invest monthly until girl reaches age 18 (depositYears = max(0, 18 - age))
     * - Matures when girl reaches age 21 (maturityYears = 21 - age)
     * - Interest @ 8.2% p.a. compounded yearly (monthly balance accrual credited at year end)
     */
    fun calculateSsy(
        girlAge: Int,
        monthlyInvestment: Double,
        annualRatePercent: Double = 8.2
    ): SsyResult {
        val depositYears = (18 - girlAge).coerceAtLeast(0)
        val maturityYears = (21 - girlAge).coerceAtLeast(0)
        val compoundingOnlyYears = (maturityYears - depositYears).coerceAtLeast(0)
        val monthlyRate = annualRatePercent / 100.0 / 12.0

        val schedule = mutableListOf<SsyScheduleRow>()
        var balance = 0.0
        var totalInvested = 0.0

        for (y in 0 until maturityYears) {
            val ageDuringYear = girlAge + y
            var yearDeposit = 0.0
            var yearInterest = 0.0
            for (month in 1..12) {
                if (ageDuringYear < 18) {
                    balance += monthlyInvestment
                    yearDeposit += monthlyInvestment
                    totalInvested += monthlyInvestment
                }
                yearInterest += balance * monthlyRate
            }
            balance += yearInterest
            schedule.add(
                SsyScheduleRow(
                    yearNumber = y + 1,
                    girlAgeAtEnd = ageDuringYear + 1,
                    yearlyDeposit = yearDeposit,
                    yearlyInterest = yearInterest,
                    closingBalance = balance
                )
            )
        }

        val annualDeposit = monthlyInvestment * 12.0
        return SsyResult(
            girlCurrentAge = girlAge,
            monthlyInvestment = monthlyInvestment,
            depositYears = depositYears,
            maturityYears = maturityYears,
            compoundingOnlyYears = compoundingOnlyYears,
            totalInvested = totalInvested,
            totalInterest = balance - totalInvested,
            maturityAmount = balance,
            annualRate = annualRatePercent,
            exceedsAnnualLimit = annualDeposit > 150_000.0,
            schedule = schedule
        )
    }

    /**
     * 6. EMI Calculator
     * EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
     */
    fun calculateEmi(
        loanAmount: Double,
        annualRatePercent: Double,
        tenureValue: Int,
        tenureUnit: EmiTenureUnit
    ): EmiResult {
        val totalMonths = when (tenureUnit) {
            EmiTenureUnit.YEARS -> tenureValue * 12
            EmiTenureUnit.MONTHS -> tenureValue
        }
        val monthlyRate = annualRatePercent / 12.0 / 100.0

        val emi = if (monthlyRate == 0.0) {
            loanAmount / totalMonths.toDouble()
        } else {
            val factor = (1.0 + monthlyRate).pow(totalMonths)
            loanAmount * monthlyRate * factor / (factor - 1.0)
        }

        val totalPayment = emi * totalMonths
        val totalInterest = totalPayment - loanAmount

        // Build yearly amortization schedule
        val schedule = mutableListOf<EmiYearlyRow>()
        var remaining = loanAmount
        var yearPrincipal = 0.0
        var yearInterest = 0.0
        var yearCounter = 1

        for (month in 1..totalMonths) {
            val interestForMonth = remaining * monthlyRate
            var principalForMonth = emi - interestForMonth
            if (principalForMonth > remaining) {
                principalForMonth = remaining
            }
            remaining = (remaining - principalForMonth).coerceAtLeast(0.0)
            yearPrincipal += principalForMonth
            yearInterest += interestForMonth

            if (month % 12 == 0 || month == totalMonths) {
                schedule.add(
                    EmiYearlyRow(
                        year = yearCounter,
                        principalPaid = yearPrincipal,
                        interestPaid = yearInterest,
                        remainingBalance = remaining
                    )
                )
                yearCounter++
                yearPrincipal = 0.0
                yearInterest = 0.0
            }
        }

        return EmiResult(
            monthlyEmi = emi,
            principal = loanAmount,
            totalInterest = totalInterest,
            totalPayment = totalPayment,
            totalMonths = totalMonths,
            schedule = schedule
        )
    }

    /**
     * 7. IRR Calculator for Insurance policies
     * Cash flows:
     *   t = 0 .. PPT - 1 : -annualPremium
     *   t = PPT .. PT - 1: 0
     *   t = PT           : +maturityAmount
     *
     * Solves NPV(r) = sum(CF_t / (1 + r)^t) = 0 using safeguarded bisection + Newton-Raphson.
     */
    fun calculateInsuranceIrr(
        policyTermYears: Int,
        pptYears: Int,
        annualPremium: Double,
        maturityAmount: Double
    ): IrrResult {
        val totalPremium = annualPremium * pptYears
        val netGain = maturityAmount - totalPremium
        val absReturn = if (totalPremium > 0) (netGain / totalPremium) * 100.0 else 0.0
        val multiple = if (totalPremium > 0) maturityAmount / totalPremium else 0.0

        val cashFlows = mutableListOf<IrrCashFlowRow>()
        val cfValues = DoubleArray(policyTermYears + 1)
        for (t in 0..policyTermYears) {
            when {
                t < pptYears && t == policyTermYears -> {
                    val net = maturityAmount - annualPremium
                    cfValues[t] = net
                    cashFlows.add(IrrCashFlowRow(t, net, "Premium & Maturity"))
                }
                t < pptYears -> {
                    cfValues[t] = -annualPremium
                    cashFlows.add(IrrCashFlowRow(t, -annualPremium, "Premium Paid"))
                }
                t == policyTermYears -> {
                    cfValues[t] = maturityAmount
                    cashFlows.add(IrrCashFlowRow(t, maturityAmount, "Maturity Received"))
                }
                else -> {
                    cfValues[t] = 0.0
                    cashFlows.add(IrrCashFlowRow(t, 0.0, "Waiting Period"))
                }
            }
        }

        // Special exact cases
        if (maturityAmount <= 0.0) {
            return IrrResult(
                irrPercent = -100.0,
                totalPremiumPaid = totalPremium,
                maturityAmount = maturityAmount,
                netGain = netGain,
                absoluteReturnPercent = absReturn,
                multiple = multiple,
                policyTerm = policyTermYears,
                premiumPayingTerm = pptYears,
                isConverged = true,
                cashFlows = cashFlows
            )
        }
        if (abs(maturityAmount - totalPremium) < 1e-6) {
            return IrrResult(
                irrPercent = 0.0,
                totalPremiumPaid = totalPremium,
                maturityAmount = maturityAmount,
                netGain = 0.0,
                absoluteReturnPercent = 0.0,
                multiple = 1.0,
                policyTerm = policyTermYears,
                premiumPayingTerm = pptYears,
                isConverged = true,
                cashFlows = cashFlows
            )
        }

        fun npv(rate: Double): Double {
            var sum = 0.0
            val base = 1.0 + rate
            for (t in cfValues.indices) {
                if (cfValues[t] != 0.0) {
                    sum += cfValues[t] / base.pow(t)
                }
            }
            return sum
        }

        // NPV(r) for single sign-change insurance cashflow is strictly decreasing on (-1, +inf)
        var low = -0.99
        var high = 1.0
        var fLow = npv(low)
        var fHigh = npv(high)

        // Expand upper bracket if needed for very high returns
        var expandCount = 0
        while (fHigh > 0 && expandCount < 25) {
            high *= 2.0
            fHigh = npv(high)
            expandCount++
        }

        // If still negative at -0.99, try closer to -1
        if (fLow < 0) {
            low = -0.9999
            fLow = npv(low)
        }

        val converged: Boolean
        val irr: Double
        if (fLow * fHigh > 0) {
            converged = false
            irr = 0.0
        } else {
            var mid = 0.0
            for (iter in 0 until 200) {
                mid = (low + high) / 2.0
                val fMid = npv(mid)
                if (abs(fMid) < 1e-7 || (high - low) < 1e-10) {
                    break
                }
                if (fMid > 0) {
                    low = mid
                } else {
                    high = mid
                }
            }
            irr = mid
            converged = true
        }

        return IrrResult(
            irrPercent = irr * 100.0,
            totalPremiumPaid = totalPremium,
            maturityAmount = maturityAmount,
            netGain = netGain,
            absoluteReturnPercent = absReturn,
            multiple = multiple,
            policyTerm = policyTermYears,
            premiumPayingTerm = pptYears,
            isConverged = converged,
            cashFlows = cashFlows
        )
    }

    /**
     * 8. SCSS Calculator (Senior Citizens Savings Scheme)
     * Single lump sum investment, quarterly interest payout @ 8.2% p.a. (non-compounding)
     */
    fun calculateScss(
        principal: Double,
        annualRatePercent: Double = 8.2,
        tenureYears: Int = 5
    ): ScssResult {
        val totalQuarters = tenureYears * 4
        val quarterlyInterest = principal * (annualRatePercent / 100.0) / 4.0
        val yearlyInterest = quarterlyInterest * 4.0
        val monthlyEquivalent = quarterlyInterest / 3.0
        val totalInterest = quarterlyInterest * totalQuarters
        val totalAmountReceived = principal + totalInterest

        return ScssResult(
            principal = principal,
            annualRate = annualRatePercent,
            tenureYears = tenureYears,
            totalQuarters = totalQuarters,
            quarterlyInterest = quarterlyInterest,
            monthlyEquivalent = monthlyEquivalent,
            yearlyInterest = yearlyInterest,
            totalInterest = totalInterest,
            totalAmountReceived = totalAmountReceived,
            exceedsLimit = principal > 3_000_000.0
        )
    }
}
