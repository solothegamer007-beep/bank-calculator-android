package com.bankcalculator.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bankcalculator.app.logic.CalculatorEngine
import com.bankcalculator.app.logic.EmiResult
import com.bankcalculator.app.logic.EmiTenureUnit
import com.bankcalculator.app.logic.Formatters
import com.bankcalculator.app.logic.IrrResult
import com.bankcalculator.app.logic.ScssResult
import com.bankcalculator.app.logic.SsyResult
import com.bankcalculator.app.ui.components.ActionButtonsRow
import com.bankcalculator.app.ui.components.CalculatorScaffold
import com.bankcalculator.app.ui.components.ChoiceBox
import com.bankcalculator.app.ui.components.ExpandableScheduleBox
import com.bankcalculator.app.ui.components.FixedRateLockChip
import com.bankcalculator.app.ui.components.FormulaBox
import com.bankcalculator.app.ui.components.InputBox
import com.bankcalculator.app.ui.components.MetricMiniBox
import com.bankcalculator.app.ui.components.NoticeBox
import com.bankcalculator.app.ui.components.ProportionBarBox
import com.bankcalculator.app.ui.components.ResultHeroBox
import com.bankcalculator.app.ui.components.ScheduleRowText
import com.bankcalculator.app.ui.theme.CalculatorType
import kotlinx.coroutines.launch
import kotlin.math.abs

// ─────────────────────────────────────────────────────────────────────────────
// 5. SSY CALCULATOR (Girl age, monthly till 18, maturity at 21 @ 8.2% yearly)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SsyCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.SSY
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)

    var ageStr by remember { mutableStateOf("3") }
    var monthlyStr by remember { mutableStateOf("5000") }
    var rateStr by remember { mutableStateOf("8.2") }
    var rateLocked by remember { mutableStateOf(true) }

    var ageErr by remember { mutableStateOf<String?>(null) }
    var monthlyErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<SsyResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val age = ageStr.toIntOrNull()
        val monthly = monthlyStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()

        ageErr = if (age == null || age < 0 || age > 17) "Enter girl's age between 0 and 17 years" else null
        monthlyErr = if (monthly == null || monthly <= 0) "Enter a valid monthly amount (> 0)" else null
        rateErr = if (rate == null || rate <= 0 || rate > 20) "Enter rate between 0.1% and 20%" else null

        if (ageErr == null && monthlyErr == null && rateErr == null) {
            result = CalculatorEngine.calculateSsy(age!!, monthly!!, rate!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Girl's Current Age",
            value = ageStr,
            onValueChange = { ageStr = it; ageErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "Years", placeholder = "3", isDecimal = false,
            helperText = "Monthly investment till age 18 • Maturity at age 21",
            errorText = ageErr
        )
        InputBox(
            label = "Monthly Investment Amount",
            value = monthlyStr,
            onValueChange = { monthlyStr = it; monthlyErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "5000",
            helperText = "Official SSY max: ₹12,500/month (₹1.5 Lakh/year)",
            errorText = monthlyErr
        )
        InputBox(
            label = "Interest Rate (Yearly Compounding)",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "8.2", readOnly = rateLocked,
            errorText = rateErr,
            trailingAction = {
                FixedRateLockChip(rateLocked, accent) { rateLocked = !rateLocked }
            },
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        // Live timeline pill box showing age -> 18 -> 21
        result?.let { r ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniBox(
                    label = "Invest Till Age 18",
                    value = "${r.depositYears} Yrs",
                    subValue = "${r.depositYears * 12} months",
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Grow Till Age 21",
                    value = "${r.maturityYears} Yrs",
                    subValue = "+${r.compoundingOnlyYears} yr no-deposit",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }

            if (r.girlCurrentAge > 10) {
                NoticeBox(
                    text = "Note: Under official Govt. SSY rules, accounts are normally opened for girls aged 10 years or below. Showing custom calculation till age 21.",
                    accentColor = accent, isWarning = true
                )
            }
            if (r.exceedsAnnualLimit) {
                NoticeBox(
                    text = "Yearly total (${Formatters.formatCurrency(r.monthlyInvestment * 12)}) exceeds the official ₹1,50,000/year SSY limit.",
                    accentColor = accent, isWarning = true
                )
            }
        }

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                ageStr = "3"; monthlyStr = "5000"; rateStr = "8.2"; rateLocked = true
                ageErr = null; monthlyErr = null; rateErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Maturity Amount (At Age 21)",
                value = Formatters.formatCurrency(r.maturityAmount),
                subtext = "${Formatters.formatShortIndian(r.maturityAmount)} • @ ${Formatters.formatPercent(r.annualRate, 1)} Yearly Compounding",
                accentColor = accent,
                badgeText = "MATURITY AGE 21"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Invested",
                    value = Formatters.formatCurrency(r.totalInvested),
                    subValue = "Till age 18 (${r.depositYears} yrs)",
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Total Interest",
                    value = Formatters.formatCurrency(r.totalInterest),
                    subValue = Formatters.formatShortIndian(r.totalInterest),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Invested", firstValue = r.totalInvested, firstColor = secondaryColor,
                secondLabel = "Interest", secondValue = r.totalInterest, secondColor = accent,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Age-by-Age SSY Schedule (Age ${r.girlCurrentAge}→21)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Age", "Deposit", "Interest", "Balance", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        "${row.girlAgeAtEnd}y",
                        if (row.yearlyDeposit > 0) Formatters.formatShortIndian(row.yearlyDeposit) else "₹0",
                        Formatters.formatShortIndian(row.yearlyInterest),
                        Formatters.formatShortIndian(row.closingBalance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "SSY Formula Used (8.2% Yearly Comp.)",
            formulaText = "Deposit Years = 18 − Girl Age\nMaturity Years = 21 − Girl Age\nInterest = Σ (Monthly Bal × 8.2% / 12), compounded yearly",
            explanation = "Monthly deposits continue until the girl turns 18. From age 18 to 21, no deposits are added while the accumulated balance continues compounding annually at 8.2% p.a.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. EMI CALCULATOR
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun EmiCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.EMI
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)

    var loanStr by remember { mutableStateOf("1000000") }
    var rateStr by remember { mutableStateOf("8.5") }
    var tenureUnit by remember { mutableStateOf(EmiTenureUnit.YEARS) }
    var tenureStr by remember { mutableStateOf("20") }

    var loanErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var tenureErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<EmiResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val loan = loanStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val tenure = tenureStr.toIntOrNull()

        loanErr = if (loan == null || loan <= 0) "Enter a valid loan amount (> 0)" else null
        rateErr = if (rate == null || rate < 0 || rate > 45) "Enter rate between 0% and 45%" else null
        tenureErr = when {
            tenure == null || tenure <= 0 -> "Enter a valid tenure (> 0)"
            tenureUnit == EmiTenureUnit.YEARS && tenure > 40 -> "Max 40 years"
            tenureUnit == EmiTenureUnit.MONTHS && tenure > 480 -> "Max 480 months (40 yrs)"
            else -> null
        }

        if (loanErr == null && rateErr == null && tenureErr == null) {
            result = CalculatorEngine.calculateEmi(loan!!, rate!!, tenure!!, tenureUnit)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Loan Amount (Principal)",
            value = loanStr,
            onValueChange = { loanStr = it; loanErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "1000000", errorText = loanErr
        )
        InputBox(
            label = "Interest Rate (Per Annum)",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "8.5", errorText = rateErr
        )
        ChoiceBox(
            label = "Tenure Unit",
            options = EmiTenureUnit.entries,
            selected = tenureUnit,
            optionLabel = { it.label },
            onSelect = { newUnit ->
                if (tenureUnit != newUnit) {
                    val cur = tenureStr.toIntOrNull() ?: 10
                    tenureStr = if (newUnit == EmiTenureUnit.MONTHS) (cur * 12).toString()
                    else (cur / 12).coerceAtLeast(1).toString()
                    tenureUnit = newUnit
                    compute(false)
                }
            },
            accentColor = accent, boxBg = bg, borderColor = border
        )
        InputBox(
            label = "Loan Tenure (${tenureUnit.label})",
            value = tenureStr,
            onValueChange = { tenureStr = it; tenureErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = tenureUnit.label,
            placeholder = if (tenureUnit == EmiTenureUnit.YEARS) "20" else "240",
            isDecimal = false, errorText = tenureErr,
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                loanStr = "1000000"; rateStr = "8.5"; tenureUnit = EmiTenureUnit.YEARS; tenureStr = "20"
                loanErr = null; rateErr = null; tenureErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Monthly EMI",
                value = Formatters.formatCurrency(r.monthlyEmi),
                subtext = "Total Payable: ${Formatters.formatCurrency(r.totalPayment)} (${r.totalMonths} EMIs)",
                accentColor = accent,
                badgeText = "PER MONTH"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Principal Amount",
                    value = Formatters.formatCurrency(r.principal),
                    subValue = Formatters.formatShortIndian(r.principal),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Total Interest",
                    value = Formatters.formatCurrency(r.totalInterest),
                    subValue = Formatters.formatShortIndian(r.totalInterest),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            MetricMiniBox(
                label = "Total Payment (Principal + Interest)",
                value = Formatters.formatCurrency(r.totalPayment),
                subValue = Formatters.formatShortIndian(r.totalPayment),
                accentColor = accent, boxBg = bg, borderColor = border,
                modifier = Modifier.fillMaxWidth()
            )
            ProportionBarBox(
                firstLabel = "Principal", firstValue = r.principal, firstColor = secondaryColor,
                secondLabel = "Interest", secondValue = r.totalInterest, secondColor = accent,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Yearly Amortization Schedule (${r.schedule.size} Yrs)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Year", "Principal", "Interest", "Balance", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        "Yr ${row.year}",
                        Formatters.formatShortIndian(row.principalPaid),
                        Formatters.formatShortIndian(row.interestPaid),
                        Formatters.formatShortIndian(row.remainingBalance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "EMI Formula Used",
            formulaText = "EMI = P × r × (1 + r)ⁿ / [(1 + r)ⁿ − 1]",
            explanation = "Where P = Loan Principal, r = Annual Rate / (12 × 100) monthly interest rate, n = Total number of monthly installments.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. IRR CALCULATOR (Insurance: PT, PPT, Premium, Maturity)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun IrrCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.IRR
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val positiveColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val negativeColor = Color(0xFFDC2626)

    var ptStr by remember { mutableStateOf("20") }
    var pptStr by remember { mutableStateOf("12") }
    var premiumStr by remember { mutableStateOf("50000") }
    var maturityStr by remember { mutableStateOf("1200000") }

    var ptErr by remember { mutableStateOf<String?>(null) }
    var pptErr by remember { mutableStateOf<String?>(null) }
    var premiumErr by remember { mutableStateOf<String?>(null) }
    var maturityErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<IrrResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val pt = ptStr.toIntOrNull()
        val ppt = pptStr.toIntOrNull()
        val premium = premiumStr.toDoubleOrNull()
        val maturity = maturityStr.toDoubleOrNull()

        ptErr = if (pt == null || pt < 1 || pt > 100) "Enter PT between 1 and 100 years" else null
        pptErr = when {
            ppt == null || ppt < 1 -> "Enter PPT (at least 1 year)"
            pt != null && ppt > pt -> "PPT cannot be greater than PT ($pt yrs)"
            else -> null
        }
        premiumErr = if (premium == null || premium <= 0) "Enter valid annual premium (> 0)" else null
        maturityErr = if (maturity == null || maturity < 0) "Enter valid maturity amount (≥ 0)" else null

        if (ptErr == null && pptErr == null && premiumErr == null && maturityErr == null) {
            result = CalculatorEngine.calculateInsuranceIrr(pt!!, ppt!!, premium!!, maturity!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "PT (Policy Term)",
                    value = ptStr,
                    onValueChange = { ptStr = it; ptErr = null; pptErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "20", isDecimal = false, errorText = ptErr
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "PPT (Pay Term)",
                    value = pptStr,
                    onValueChange = { pptStr = it; pptErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "12", isDecimal = false, errorText = pptErr
                )
            }
        }
        InputBox(
            label = "Annual Premium Amount",
            value = premiumStr,
            onValueChange = { premiumStr = it; premiumErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "50000",
            helperText = "Paid at the start of each year for PPT years",
            errorText = premiumErr
        )
        InputBox(
            label = "Maturity Amount",
            value = maturityStr,
            onValueChange = { maturityStr = it; maturityErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "1200000",
            helperText = "Total payout received at end of Policy Term (PT)",
            errorText = maturityErr,
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                ptStr = "20"; pptStr = "12"; premiumStr = "50000"; maturityStr = "1200000"
                ptErr = null; pptErr = null; premiumErr = null; maturityErr = null
                compute(false)
            }
        )

        result?.let { r ->
            val heroColor = when {
                !r.isConverged -> accent
                r.irrPercent > 0 -> accent
                r.irrPercent < 0 -> negativeColor
                else -> Color(0xFF64748B)
            }
            ResultHeroBox(
                label = "Internal Rate of Return (IRR)",
                value = if (r.isConverged) "${Formatters.formatPercent(r.irrPercent)} p.a." else "N/A",
                subtext = when {
                    !r.isConverged -> "Could not solve IRR for these inputs"
                    r.netGain >= 0 -> "Gain: ${Formatters.formatCurrencySigned(r.netGain)} (${"%.2f".format(r.multiple)}x return)"
                    else -> "Loss: ${Formatters.formatCurrency(r.netGain)} (${"%.2f".format(r.multiple)}x return)"
                },
                accentColor = heroColor,
                badgeText = "PT ${r.policyTerm} / PPT ${r.premiumPayingTerm}"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Premium Paid",
                    value = Formatters.formatCurrency(r.totalPremiumPaid),
                    subValue = "${r.premiumPayingTerm} yearly premiums",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = if (r.netGain >= 0) "Net Gain" else "Net Loss",
                    value = Formatters.formatCurrency(abs(r.netGain)),
                    subValue = "Abs: ${Formatters.formatPercent(r.absoluteReturnPercent)}",
                    accentColor = if (r.netGain >= 0) positiveColor else negativeColor,
                    boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Premium Paid", firstValue = r.totalPremiumPaid, firstColor = accent,
                secondLabel = "Net Gain", secondValue = r.netGain.coerceAtLeast(0.0), secondColor = positiveColor,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Insurance Cash Flow Table (Year 0→${r.policyTerm})",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Year", "Type", "Cash Flow", "Net", isHeader = true, accentColor = accent)
                r.cashFlows.forEach { cf ->
                    val flowStr = when {
                        cf.cashFlow < 0 -> "-${Formatters.formatShortIndian(abs(cf.cashFlow))}"
                        cf.cashFlow > 0 -> "+${Formatters.formatShortIndian(cf.cashFlow)}"
                        else -> "₹0"
                    }
                    ScheduleRowText(
                        "Yr ${cf.year}",
                        when {
                            cf.cashFlow < 0 -> "Out"
                            cf.cashFlow > 0 -> "In"
                            else -> "Wait"
                        },
                        flowStr,
                        if (cf.cashFlow == 0.0) "—" else if (cf.cashFlow > 0) "Maturity" else "Premium"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "Insurance IRR Formula Used",
            formulaText = "NPV(r) = Σ [CFₜ / (1 + r)ᵗ] = 0",
            explanation = "Cash flows: Year 0 to PPT−1 = −Annual Premium (outflow); Year PPT to PT−1 = ₹0; Year PT = +Maturity Amount (inflow). Solved numerically to find the exact annualized return r (%).",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 8. SCSS CALCULATOR (Single Investment, Quarterly Interest @ 8.2% p.a.)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ScssCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.SCSS
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var principalStr by remember { mutableStateOf("1500000") }
    var rateStr by remember { mutableStateOf("8.2") }
    var rateLocked by remember { mutableStateOf(true) }
    var tenureYears by remember { mutableStateOf(5) }

    var principalErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<ScssResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val principal = principalStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()

        principalErr = if (principal == null || principal <= 0) "Enter a valid deposit amount (> 0)" else null
        rateErr = if (rate == null || rate <= 0 || rate > 20) "Enter rate between 0.1% and 20%" else null

        if (principalErr == null && rateErr == null) {
            result = CalculatorEngine.calculateScss(principal!!, rate!!, tenureYears)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Single Investment Amount (Lump Sum)",
            value = principalStr,
            onValueChange = { principalStr = it; principalErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "1500000",
            helperText = "Official SCSS limit: Min ₹1,000 • Max ₹30,00,000",
            errorText = principalErr
        )
        InputBox(
            label = "Annual Interest Rate (Quarterly Payout)",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "8.2", readOnly = rateLocked,
            errorText = rateErr,
            trailingAction = {
                FixedRateLockChip(rateLocked, accent) { rateLocked = !rateLocked }
            },
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )
        ChoiceBox(
            label = "Account Tenure (5 Yrs standard, +3 Yrs extension)",
            options = listOf(5, 8),
            selected = tenureYears,
            optionLabel = { if (it == 5) "5 Years (20 Qtrs)" else "8 Years (32 Qtrs)" },
            onSelect = { tenureYears = it; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border
        )

        result?.takeIf { it.exceedsLimit }?.let {
            NoticeBox(
                text = "Your deposit (${Formatters.formatCurrency(it.principal)}) exceeds the official SCSS maximum limit of ₹30,00,000 per individual.",
                accentColor = accent, isWarning = true
            )
        }

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                principalStr = "1500000"; rateStr = "8.2"; rateLocked = true; tenureYears = 5
                principalErr = null; rateErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Quarterly Interest Payout",
                value = Formatters.formatCurrency(r.quarterlyInterest, showDecimals = true),
                subtext = "Paid every quarter • ${r.totalQuarters} payouts over ${r.tenureYears} years",
                accentColor = accent,
                badgeText = "${Formatters.formatPercent(r.annualRate, 1)} P.A."
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Yearly Interest",
                    value = Formatters.formatCurrency(r.yearlyInterest),
                    subValue = "4 quarterly payouts",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Monthly Equiv.",
                    value = Formatters.formatCurrency(r.monthlyEquivalent),
                    subValue = "Quarterly ÷ 3",
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Interest (${r.tenureYears} Yrs)",
                    value = Formatters.formatCurrency(r.totalInterest),
                    subValue = Formatters.formatShortIndian(r.totalInterest),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Total Received",
                    value = Formatters.formatCurrency(r.totalAmountReceived),
                    subValue = "Principal + Interest",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Principal Returned", firstValue = r.principal, firstColor = accent,
                secondLabel = "Total Interest", secondValue = r.totalInterest, secondColor = secondaryColor,
                borderColor = border
            )

            // Quarterly Payout Schedule Dates Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "QUARTERLY INTEREST PAYOUT DATES",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("31 Mar", "30 Jun", "30 Sep", "31 Dec").forEach { date ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = date,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = Formatters.formatShortIndian(r.quarterlyInterest),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FormulaBox(
            formulaTitle = "SCSS Formula Used (8.2% p.a.)",
            formulaText = "Quarterly Interest = (P × r / 100) ÷ 4\nTotal Interest = Quarterly Interest × 4 × Tenure Years\nMaturity = Principal Returned + Total Interest Received",
            explanation = "SCSS pays simple interest every quarter (non-compounding). Your original single investment amount (Principal) is returned in full at maturity.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}
