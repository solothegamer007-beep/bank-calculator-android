package com.bankcalculator.app.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CalculatorEngineTest {

    @Test
    fun sipMonthly_standardCase() {
        val result = CalculatorEngine.calculateSip(
            monthlyInvestment = 5000.0,
            annualRatePercent = 12.0,
            years = 10
        )
        assertEquals(600_000.0, result.totalInvested, 0.01)
        // Standard Indian SIP formula (annuity due): 5000 * (((1.01)^120 - 1)/0.01) * 1.01 ≈ 11,61,695
        assertEquals(1_161_695.38, result.maturityValue, 1.0)
        assertEquals(result.maturityValue - result.totalInvested, result.estimatedReturns, 0.01)
        assertEquals(10, result.schedule.size)
    }

    @Test
    fun sipMonthly_zeroRate() {
        val result = CalculatorEngine.calculateSip(2000.0, 0.0, 5)
        assertEquals(120_000.0, result.maturityValue, 0.01)
        assertEquals(0.0, result.estimatedReturns, 0.01)
    }

    @Test
    fun fd_yearsMonthsDays() {
        val fdYears = CalculatorEngine.calculateFd(100_000.0, 7.0, 5.0, FdTenureUnit.YEARS, FdInterestMode.QUARTERLY)
        // 100000 * (1 + 0.07/4)^(20) ≈ 141477.82
        assertEquals(141_477.82, fdYears.maturityAmount, 0.5)

        val fdMonths = CalculatorEngine.calculateFd(100_000.0, 7.0, 12.0, FdTenureUnit.MONTHS, FdInterestMode.QUARTERLY)
        // 1 year quarterly effective rate = (1 + 0.0175)^4 - 1 ≈ 7.1859%
        assertEquals(107_185.90, fdMonths.maturityAmount, 0.5)
        assertEquals(7.1859, fdMonths.effectiveYieldPercent, 0.01)

        val fdDaysSimple = CalculatorEngine.calculateFd(100_000.0, 6.0, 90.0, FdTenureUnit.DAYS, FdInterestMode.SIMPLE)
        assertEquals(100_000.0 + 100_000.0 * 0.06 * 90.0 / 365.0, fdDaysSimple.maturityAmount, 0.5)
    }

    @Test
    fun ulip_yearlyWithPptLessThanPt() {
        val result = CalculatorEngine.calculateUlip(
            yearlyPremium = 100_000.0,
            annualReturnPercent = 10.0,
            pptYears = 5,
            ptYears = 10,
            annualChargesPercent = 0.0
        )
        assertEquals(500_000.0, result.totalInvested, 0.01)
        // After 5 yrs annuity due @10% = 671,561; grows 5 more yrs @10% = 1,081,555.76
        assertEquals(1_081_555.76, result.maturityValue, 1.0)
        assertEquals(10, result.schedule.size)
    }

    @Test
    fun ppf_yearlyClassicValue() {
        // Classic Indian PPF benchmark: ₹1,50,000/yr for 15 yrs @ 7.1% = ₹40,68,209
        val result = CalculatorEngine.calculatePpf(150_000.0, PpfMode.YEARLY, 15, 7.1)
        assertEquals(2_250_000.0, result.totalInvested, 0.01)
        assertEquals(4_068_209.0, result.maturityValue, 2.0)
        assertEquals(1_818_209.0, result.totalInterest, 2.0)
    }

    @Test
    fun ppf_monthlyMode() {
        val result = CalculatorEngine.calculatePpf(12_500.0, PpfMode.MONTHLY, 15, 7.1)
        assertEquals(2_250_000.0, result.totalInvested, 0.01)
        // Monthly deposits accrue slightly less interest than lump sum on April 5
        assertTrue(result.maturityValue < 4_068_209.0)
        assertTrue(result.maturityValue > 3_900_000.0)
        assertEquals(false, result.exceedsAnnualLimit)
    }

    @Test
    fun ssy_girlAge3MonthlyTill18Maturity21() {
        val result = CalculatorEngine.calculateSsy(girlAge = 3, monthlyInvestment = 5000.0, annualRatePercent = 8.2)
        assertEquals(15, result.depositYears)
        assertEquals(18, result.maturityYears)
        assertEquals(3, result.compoundingOnlyYears)
        assertEquals(900_000.0, result.totalInvested, 0.01)
        assertEquals(18, result.schedule.size)
        assertEquals(21, result.schedule.last().girlAgeAtEnd)
        assertEquals(0.0, result.schedule.last().yearlyDeposit, 0.01)
        assertEquals(2_189_159.22, result.maturityAmount, 1.0)
        assertEquals(1_289_159.22, result.totalInterest, 1.0)
    }

    @Test
    fun emi_standardHomeLoan() {
        val result = CalculatorEngine.calculateEmi(1_000_000.0, 8.5, 20, EmiTenureUnit.YEARS)
        // ₹10L @ 8.5% for 20 yrs ≈ ₹8,678.23/month
        assertEquals(8_678.23, result.monthlyEmi, 0.5)
        assertEquals(240, result.totalMonths)
        assertEquals(0.0, result.schedule.last().remainingBalance, 1.0)
    }

    @Test
    fun irr_insurancePositiveAndNegative() {
        // Known exact case: pay 10000 at t=0, get 12100 at t=2 => IRR = 10%
        val exact = CalculatorEngine.calculateInsuranceIrr(
            policyTermYears = 2,
            pptYears = 1,
            annualPremium = 10_000.0,
            maturityAmount = 12_100.0
        )
        assertTrue(exact.isConverged)
        assertEquals(10.0, exact.irrPercent, 0.01)

        // Realistic endowment: PT=20, PPT=12, Premium=50000, Maturity=1200000
        val endo = CalculatorEngine.calculateInsuranceIrr(20, 12, 50_000.0, 1_200_000.0)
        assertTrue(endo.isConverged)
        assertEquals(600_000.0, endo.totalPremiumPaid, 0.01)
        // Verify NPV at returned IRR is essentially 0
        var npv = 0.0
        val r = endo.irrPercent / 100.0
        for (cf in endo.cashFlows) {
            npv += cf.cashFlow / Math.pow(1.0 + r, cf.year.toDouble())
        }
        assertTrue(abs(npv) < 1.0)

        // Loss case: maturity < total premium
        val loss = CalculatorEngine.calculateInsuranceIrr(10, 5, 10_000.0, 40_000.0)
        assertTrue(loss.isConverged)
        assertTrue(loss.irrPercent < 0.0)
    }

    @Test
    fun scss_quarterlyPayout() {
        val result = CalculatorEngine.calculateScss(principal = 1_500_000.0, annualRatePercent = 8.2, tenureYears = 5)
        // 15,00,000 * 8.2% / 4 = ₹30,750/quarter
        assertEquals(30_750.0, result.quarterlyInterest, 0.01)
        assertEquals(123_000.0, result.yearlyInterest, 0.01)
        assertEquals(615_000.0, result.totalInterest, 0.01)
        assertEquals(2_115_000.0, result.totalAmountReceived, 0.01)
        assertEquals(20, result.totalQuarters)
        assertEquals(false, result.exceedsLimit)
    }

    @Test
    fun mis_daysMonthsYearsMonthlyPayout() {
        val misYears = CalculatorEngine.calculateMis(900_000.0, 7.4, 5.0, MisTenureUnit.YEARS)
        // 9,00,000 * 7.4% / 12 = ₹5,550/month
        assertEquals(5_550.0, misYears.monthlyIncome, 0.01)
        assertEquals(66_600.0, misYears.yearlyIncome, 0.01)
        assertEquals(333_000.0, misYears.totalInterest, 0.01)
        assertEquals(false, misYears.exceedsSingleLimit)

        val misMonths = CalculatorEngine.calculateMis(600_000.0, 7.2, 18.0, MisTenureUnit.MONTHS)
        assertEquals(3_600.0, misMonths.monthlyIncome, 0.01)
        assertEquals(64_800.0, misMonths.totalInterest, 0.01)

        val misDays = CalculatorEngine.calculateMis(365_000.0, 7.0, 100.0, MisTenureUnit.DAYS)
        assertEquals(365_000.0 * 0.07 * 100.0 / 365.0, misDays.totalInterest, 0.01)
    }

    @Test
    fun kvp_default75Percent115Months() {
        val result = CalculatorEngine.calculateKvp(100_000.0, 7.5, 115)
        // 100000 * (1.075)^(115/12) = 199,985.17 (doubles at 115 mos)
        assertEquals(199_985.17, result.maturityAmount, 0.5)
        assertEquals("9 Yrs 7 Mos", result.tenureText)
        assertEquals(10, result.schedule.size) // Yr 1..9 + 115m
    }

    @Test
    fun apy_officialPfrdaValues() {
        assertEquals(23, CalculatorEngine.APY_CHART.size)
        val a18 = CalculatorEngine.calculateApy(18, 1000, ApyFrequency.MONTHLY)
        assertEquals(42, a18.monthlyContribution)
        assertEquals(42, a18.contributionYears)
        assertEquals(170_000L, a18.indicativeCorpus)

        val a30 = CalculatorEngine.calculateApy(30, 5000, ApyFrequency.MONTHLY)
        assertEquals(577, a30.monthlyContribution)
        assertEquals(30, a30.contributionYears)
        assertEquals(577L * 360L, a30.totalContribution)
        assertEquals(850_000L, a30.indicativeCorpus)

        val a40 = CalculatorEngine.calculateApy(40, 5000, ApyFrequency.QUARTERLY)
        assertEquals(1454, a40.monthlyContribution)
        assertEquals(1454 * 3, a40.periodicContribution)
        assertEquals(20, a40.contributionYears)
    }

    @Test
    fun nps_bothWithdrawalScenarios() {
        val result = CalculatorEngine.calculateNps(
            monthlyInvestment = 5000.0,
            currentAge = 30,
            retirementAge = 60,
            roiPercent = 10.0,
            annuityRatePercent = 6.0
        )
        assertEquals(30, result.investmentYears)
        assertEquals(1_800_000.0, result.totalInvested, 0.01)
        assertTrue(result.totalCorpus > 11_000_000.0)
        // Option 2 is 40% of Option 1 pension
        assertEquals(result.pensionWithoutWithdrawal * 0.40, result.pensionAfter60Withdrawal, 0.01)
        assertEquals(result.totalCorpus * 0.60, result.withdrawal60Percent, 0.01)
        assertEquals(result.totalCorpus * 0.40, result.annuity40Percent, 0.01)
    }
}
