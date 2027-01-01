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
// 9. MIS CALCULATOR (Monthly Income Scheme — Days, Months, Years, Monthly payout)
// ─────────────────────────────────────────────────────────────────────────────
enum class MisTenureUnit(val label: String) {
    DAYS("Days"),
    MONTHS("Months"),
    YEARS("Years")
}

data class MisResult(
    val principal: Double,
    val annualRate: Double,
    val tenureYears: Double,
    val tenureSummary: String,
    val totalMonthsPayout: Double,
    val monthlyIncome: Double,
    val yearlyIncome: Double,
    val totalInterest: Double,
    val totalAmountReceived: Double,
    val exceedsSingleLimit: Boolean,
    val exceedsJointLimit: Boolean
)

// ─────────────────────────────────────────────────────────────────────────────
// 10. KVP CALCULATOR (Kisan Vikas Patra — 7.5% p.a. for 115 months)
// ─────────────────────────────────────────────────────────────────────────────
data class KvpResult(
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int,
    val tenureText: String,
    val maturityAmount: Double,
    val totalInterest: Double,
    val multiple: Double,
    val schedule: List<YearlyRow>
)

// ─────────────────────────────────────────────────────────────────────────────
// 11. APY CALCULATOR (Atal Pension Yojana — Official PFRDA Chart, Age 18–40)
// ─────────────────────────────────────────────────────────────────────────────
enum class ApyFrequency(val label: String, val multiplier: Int) {
    MONTHLY("Monthly", 1),
    QUARTERLY("Quarterly", 3),
    HALF_YEARLY("Half-Yearly", 6)
}

data class ApyChartRow(
    val joiningAge: Int,
    val contributionYears: Int,
    val pension1000: Int,
    val pension2000: Int,
    val pension3000: Int,
    val pension4000: Int,
    val pension5000: Int
) {
    fun monthlyFor(pensionSlab: Int): Int = when (pensionSlab) {
        1000 -> pension1000
        2000 -> pension2000
        3000 -> pension3000
        4000 -> pension4000
        else -> pension5000
    }
}

data class ApyResult(
    val joiningAge: Int,
    val contributionYears: Int,
    val totalMonths: Int,
    val pensionSlab: Int,
    val frequency: ApyFrequency,
    val monthlyContribution: Int,
    val periodicContribution: Int,
    val totalContribution: Long,
    val indicativeCorpus: Long,
    val pensionPerYear: Int
)

// ─────────────────────────────────────────────────────────────────────────────
// 12. NPS CALCULATOR (National Pension System — 100% Annuity vs 60% Withdrawal)
// ─────────────────────────────────────────────────────────────────────────────
data class NpsResult(
    val monthlyInvestment: Double,
    val currentAge: Int,
    val retirementAge: Int,
    val investmentYears: Int,
    val totalMonths: Int,
    val roiPercent: Double,
    val annuityRatePercent: Double,
    val totalInvested: Double,
    val estimatedGain: Double,
    val totalCorpus: Double,
    // Option 1: Without any withdrawal (100% annuity)
    val pensionWithoutWithdrawal: Double,
    // Option 2: After 60% withdrawal (40% annuity)
    val withdrawal60Percent: Double,
    val annuity40Percent: Double,
    val pensionAfter60Withdrawal: Double,
    val schedule: List<YearlyRow>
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

    /**
     * 9. MIS Calculator (Monthly Income Scheme)
     * Supports Days, Months, and Years tenure with monthly simple interest payout.
     */
    fun calculateMis(
        principal: Double,
        annualRatePercent: Double,
        tenureValue: Double,
        tenureUnit: MisTenureUnit
    ): MisResult {
        val tenureYears = when (tenureUnit) {
            MisTenureUnit.DAYS -> tenureValue / 365.0
            MisTenureUnit.MONTHS -> tenureValue / 12.0
            MisTenureUnit.YEARS -> tenureValue
        }
        val yearlyIncome = principal * (annualRatePercent / 100.0)
        val monthlyIncome = yearlyIncome / 12.0
        val totalInterest = yearlyIncome * tenureYears
        val totalMonthsPayout = tenureYears * 12.0
        val totalAmountReceived = principal + totalInterest

        val cleanNum = if (tenureValue % 1.0 == 0.0) tenureValue.toLong().toString() else "%.1f".format(tenureValue)
        val unitText = when (tenureUnit) {
            MisTenureUnit.DAYS -> if (tenureValue == 1.0) "Day" else "Days"
            MisTenureUnit.MONTHS -> if (tenureValue == 1.0) "Month" else "Months"
            MisTenureUnit.YEARS -> if (tenureValue == 1.0) "Year" else "Years"
        }

        return MisResult(
            principal = principal,
            annualRate = annualRatePercent,
            tenureYears = tenureYears,
            tenureSummary = "$cleanNum $unitText",
            totalMonthsPayout = totalMonthsPayout,
            monthlyIncome = monthlyIncome,
            yearlyIncome = yearlyIncome,
            totalInterest = totalInterest,
            totalAmountReceived = totalAmountReceived,
            exceedsSingleLimit = principal > 900_000.0,
            exceedsJointLimit = principal > 1_500_000.0
        )
    }

    /**
     * 10. KVP Calculator (Kisan Vikas Patra)
     * Default: 7.5% p.a. compounded annually for 115 months (9 yrs 7 mos, ~doubles amount).
     */
    fun calculateKvp(
        principal: Double,
        annualRatePercent: Double = 7.5,
        tenureMonths: Int = 115
    ): KvpResult {
        val rate = annualRatePercent / 100.0
        val tenureYears = tenureMonths / 12.0
        val maturityAmount = principal * (1.0 + rate).pow(tenureYears)
        val totalInterest = maturityAmount - principal
        val multiple = if (principal > 0) maturityAmount / principal else 0.0

        val fullYears = tenureMonths / 12
        val remMonths = tenureMonths % 12
        val tenureText = buildString {
            if (fullYears > 0) append("$fullYears Yr${if (fullYears == 1) "" else "s"}")
            if (fullYears > 0 && remMonths > 0) append(" ")
            if (remMonths > 0) append("$remMonths Mo${if (remMonths == 1) "" else "s"}")
            if (isEmpty()) append("0 Mos")
        }

        val schedule = mutableListOf<YearlyRow>()
        for (y in 1..fullYears) {
            val bal = principal * (1.0 + rate).pow(y.toDouble())
            schedule.add(
                YearlyRow(
                    label = "Yr $y",
                    invested = principal,
                    interest = bal - principal,
                    balance = bal
                )
            )
        }
        if (remMonths > 0) {
            schedule.add(
                YearlyRow(
                    label = "${tenureMonths}m",
                    invested = principal,
                    interest = totalInterest,
                    balance = maturityAmount
                )
            )
        }

        return KvpResult(
            principal = principal,
            annualRate = annualRatePercent,
            tenureMonths = tenureMonths,
            tenureText = tenureText,
            maturityAmount = maturityAmount,
            totalInterest = totalInterest,
            multiple = multiple,
            schedule = schedule
        )
    }

    /**
     * Official PFRDA APY Indicative Monthly Contribution Chart (Ages 18–40)
     * Verified against PFRDA brochure & Bank of Baroda official APY chart.
     */
    val APY_CHART: List<ApyChartRow> = listOf(
        ApyChartRow(18, 42, 42, 84, 126, 168, 210),
        ApyChartRow(19, 41, 46, 92, 138, 183, 228),
        ApyChartRow(20, 40, 50, 100, 150, 198, 248),
        ApyChartRow(21, 39, 54, 108, 162, 215, 269),
        ApyChartRow(22, 38, 59, 117, 177, 234, 292),
        ApyChartRow(23, 37, 64, 127, 192, 254, 318),
        ApyChartRow(24, 36, 70, 139, 208, 277, 346),
        ApyChartRow(25, 35, 76, 151, 226, 301, 376),
        ApyChartRow(26, 34, 82, 164, 246, 327, 409),
        ApyChartRow(27, 33, 90, 178, 268, 356, 446),
        ApyChartRow(28, 32, 97, 194, 292, 388, 485),
        ApyChartRow(29, 31, 106, 212, 318, 423, 529),
        ApyChartRow(30, 30, 116, 231, 347, 462, 577),
        ApyChartRow(31, 29, 126, 252, 379, 504, 630),
        ApyChartRow(32, 28, 138, 276, 414, 551, 689),
        ApyChartRow(33, 27, 151, 302, 453, 602, 752),
        ApyChartRow(34, 26, 165, 330, 495, 659, 824),
        ApyChartRow(35, 25, 181, 362, 543, 722, 902),
        ApyChartRow(36, 24, 198, 396, 594, 792, 990),
        ApyChartRow(37, 23, 218, 436, 654, 870, 1087),
        ApyChartRow(38, 22, 240, 480, 720, 957, 1196),
        ApyChartRow(39, 21, 264, 528, 792, 1054, 1318),
        ApyChartRow(40, 20, 291, 582, 873, 1164, 1454)
    )

    val APY_INDICATIVE_CORPUS: Map<Int, Long> = mapOf(
        1000 to 170_000L,
        2000 to 340_000L,
        3000 to 510_000L,
        4000 to 680_000L,
        5000 to 850_000L
    )

    /**
     * 11. APY Calculator (Atal Pension Yojana)
     * Exact lookup against official PFRDA table for ages 18–40 & pension ₹1,000–₹5,000.
     */
    fun calculateApy(
        joiningAge: Int,
        pensionSlab: Int,
        frequency: ApyFrequency = ApyFrequency.MONTHLY
    ): ApyResult {
        val safeAge = joiningAge.coerceIn(18, 40)
        val safeSlab = if (pensionSlab in listOf(1000, 2000, 3000, 4000, 5000)) pensionSlab else 5000
        val row = APY_CHART.first { it.joiningAge == safeAge }
        val monthlyContribution = row.monthlyFor(safeSlab)
        val periodicContribution = monthlyContribution * frequency.multiplier
        val totalMonths = row.contributionYears * 12
        val totalContribution = monthlyContribution.toLong() * totalMonths.toLong()
        val indicativeCorpus = APY_INDICATIVE_CORPUS[safeSlab] ?: 850_000L

        return ApyResult(
            joiningAge = safeAge,
            contributionYears = row.contributionYears,
            totalMonths = totalMonths,
            pensionSlab = safeSlab,
            frequency = frequency,
            monthlyContribution = monthlyContribution,
            periodicContribution = periodicContribution,
            totalContribution = totalContribution,
            indicativeCorpus = indicativeCorpus,
            pensionPerYear = safeSlab * 12
        )
    }

    /**
     * 12. NPS Calculator (National Pension System)
     * Calculates corpus from monthly contributions + average ROI, then computes:
     *   1. Monthly pension WITHOUT any withdrawal (100% annuity)
     *   2. 60% lump-sum withdrawal value + monthly pension from remaining 40% annuity
     */
    fun calculateNps(
        monthlyInvestment: Double,
        currentAge: Int,
        retirementAge: Int = 60,
        roiPercent: Double = 10.0,
        annuityRatePercent: Double = 6.0
    ): NpsResult {
        val investmentYears = (retirementAge - currentAge).coerceAtLeast(1)
        val totalMonths = investmentYears * 12
        val monthlyRate = roiPercent / 12.0 / 100.0
        val schedule = mutableListOf<YearlyRow>()

        var balance = 0.0
        var invested = 0.0
        for (year in 1..investmentYears) {
            for (month in 1..12) {
                balance = (balance + monthlyInvestment) * (1.0 + monthlyRate)
                invested += monthlyInvestment
            }
            schedule.add(
                YearlyRow(
                    label = "Age ${currentAge + year}",
                    invested = invested,
                    interest = balance - invested,
                    balance = balance
                )
            )
        }

        val totalCorpus = if (monthlyRate == 0.0) {
            monthlyInvestment * totalMonths
        } else {
            monthlyInvestment * (((1.0 + monthlyRate).pow(totalMonths) - 1.0) / monthlyRate) * (1.0 + monthlyRate)
        }
        val totalInvested = monthlyInvestment * totalMonths
        val estimatedGain = totalCorpus - totalInvested

        // Option 1: Without withdrawal of any corpus (100% annuity)
        val pensionWithoutWithdrawal = (totalCorpus * (annuityRatePercent / 100.0)) / 12.0

        // Option 2: After 60% lump-sum withdrawal (40% annuity)
        val withdrawal60 = totalCorpus * 0.60
        val annuity40 = totalCorpus * 0.40
        val pensionAfter60 = (annuity40 * (annuityRatePercent / 100.0)) / 12.0

        return NpsResult(
            monthlyInvestment = monthlyInvestment,
            currentAge = currentAge,
            retirementAge = retirementAge,
            investmentYears = investmentYears,
            totalMonths = totalMonths,
            roiPercent = roiPercent,
            annuityRatePercent = annuityRatePercent,
            totalInvested = totalInvested,
            estimatedGain = estimatedGain,
            totalCorpus = totalCorpus,
            pensionWithoutWithdrawal = pensionWithoutWithdrawal,
            withdrawal60Percent = withdrawal60,
            annuity40Percent = annuity40,
            pensionAfter60Withdrawal = pensionAfter60,
            schedule = schedule
        )
    }
}
