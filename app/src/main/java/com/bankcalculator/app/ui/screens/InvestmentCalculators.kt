package com.bankcalculator.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.bankcalculator.app.logic.CalculatorEngine
import com.bankcalculator.app.logic.FdInterestMode
import com.bankcalculator.app.logic.FdResult
import com.bankcalculator.app.logic.FdTenureUnit
import com.bankcalculator.app.logic.Formatters
import com.bankcalculator.app.logic.PpfMode
import com.bankcalculator.app.logic.PpfResult
import com.bankcalculator.app.logic.SipResult
import com.bankcalculator.app.logic.UlipResult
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

// ─────────────────────────────────────────────────────────────────────────────
// 1. SIP CALCULATOR (Monthly)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SipCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.SIP
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0EA5E9)

    var monthlyStr by remember { mutableStateOf("5000") }
    var rateStr by remember { mutableStateOf("12") }
    var yearsStr by remember { mutableStateOf("10") }

    var monthlyErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var yearsErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<SipResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val monthly = monthlyStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val years = yearsStr.toIntOrNull()

        monthlyErr = if (monthly == null || monthly <= 0) "Enter a valid monthly amount (> 0)" else null
        rateErr = if (rate == null || rate < 0 || rate > 50) "Enter rate between 0% and 50%" else null
        yearsErr = if (years == null || years < 1 || years > 50) "Enter tenure between 1 and 50 years" else null

        if (monthlyErr == null && rateErr == null && yearsErr == null) {
            result = CalculatorEngine.calculateSip(monthly!!, rate!!, years!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Monthly Investment Amount",
            value = monthlyStr,
            onValueChange = { monthlyStr = it; monthlyErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "5000", errorText = monthlyErr,
            helperText = "Invested at the start of every month"
        )
        InputBox(
            label = "Expected Annual Return Rate",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "12", errorText = rateErr
        )
        InputBox(
            label = "Investment Period",
            value = yearsStr,
            onValueChange = { yearsStr = it; yearsErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "Years", placeholder = "10", isDecimal = false,
            errorText = yearsErr, imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                monthlyStr = "5000"; rateStr = "12"; yearsStr = "10"
                monthlyErr = null; rateErr = null; yearsErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Estimated Maturity Value",
                value = Formatters.formatCurrency(r.maturityValue),
                subtext = "${Formatters.formatShortIndian(r.maturityValue)} • ${r.totalMonths} Monthly SIPs",
                accentColor = accent,
                badgeText = "MONTHLY SIP"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Invested",
                    value = Formatters.formatCurrency(r.totalInvested),
                    subValue = Formatters.formatShortIndian(r.totalInvested),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Est. Wealth Gain",
                    value = Formatters.formatCurrency(r.estimatedReturns),
                    subValue = Formatters.formatShortIndian(r.estimatedReturns),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Invested", firstValue = r.totalInvested, firstColor = secondaryColor,
                secondLabel = "Returns", secondValue = r.estimatedReturns, secondColor = accent,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Year-by-Year Growth (${r.schedule.size} Yrs)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Year", "Invested", "Gain", "Value", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        row.label,
                        Formatters.formatShortIndian(row.invested),
                        Formatters.formatShortIndian(row.interest),
                        Formatters.formatShortIndian(row.balance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "SIP Formula Used",
            formulaText = "FV = P × [((1 + i)ⁿ − 1) / i] × (1 + i)",
            explanation = "Where P = Monthly Investment, i = Annual Rate / (12 × 100), n = Years × 12 months. Uses standard Indian annuity-due compounding (deposit at start of each month).",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. FD CALCULATOR (Days, Months, Years)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FdCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.FD
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var principalStr by remember { mutableStateOf("100000") }
    var rateStr by remember { mutableStateOf("7.0") }
    var tenureUnit by remember { mutableStateOf(FdTenureUnit.YEARS) }
    var tenureStr by remember { mutableStateOf("5") }
    var interestMode by remember { mutableStateOf(FdInterestMode.QUARTERLY) }

    var principalErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var tenureErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<FdResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val principal = principalStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val tenure = tenureStr.toDoubleOrNull()

        principalErr = if (principal == null || principal <= 0) "Enter a valid deposit amount (> 0)" else null
        rateErr = if (rate == null || rate < 0 || rate > 30) "Enter rate between 0% and 30%" else null
        tenureErr = when {
            tenure == null || tenure <= 0 -> "Enter a valid tenure (> 0)"
            tenureUnit == FdTenureUnit.DAYS && tenure > 18250 -> "Max 18,250 days (~50 yrs)"
            tenureUnit == FdTenureUnit.MONTHS && tenure > 600 -> "Max 600 months (50 yrs)"
            tenureUnit == FdTenureUnit.YEARS && tenure > 50 -> "Max 50 years"
            else -> null
        }

        if (principalErr == null && rateErr == null && tenureErr == null) {
            result = CalculatorEngine.calculateFd(principal!!, rate!!, tenure!!, tenureUnit, interestMode)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Deposit Amount (Principal)",
            value = principalStr,
            onValueChange = { principalStr = it; principalErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "100000", errorText = principalErr
        )
        InputBox(
            label = "Annual Interest Rate",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "7.0", errorText = rateErr
        )
        ChoiceBox(
            label = "Select Tenure Unit (Day / Month / Year)",
            options = FdTenureUnit.entries,
            selected = tenureUnit,
            optionLabel = { it.label },
            onSelect = { newUnit ->
                if (tenureUnit != newUnit) {
                    tenureUnit = newUnit
                    tenureStr = when (newUnit) {
                        FdTenureUnit.DAYS -> "90"
                        FdTenureUnit.MONTHS -> "18"
                        FdTenureUnit.YEARS -> "5"
                    }
                    interestMode = if (newUnit == FdTenureUnit.DAYS) FdInterestMode.SIMPLE else FdInterestMode.QUARTERLY
                    compute(false)
                }
            },
            accentColor = accent, boxBg = bg, borderColor = border
        )
        InputBox(
            label = "FD Tenure (${tenureUnit.label})",
            value = tenureStr,
            onValueChange = { tenureStr = it; tenureErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = tenureUnit.label,
            placeholder = when (tenureUnit) {
                FdTenureUnit.DAYS -> "90"
                FdTenureUnit.MONTHS -> "18"
                FdTenureUnit.YEARS -> "5"
            },
            isDecimal = tenureUnit == FdTenureUnit.YEARS,
            errorText = tenureErr,
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )
        ChoiceBox(
            label = "Interest Calculation Method",
            options = FdInterestMode.entries,
            selected = interestMode,
            optionLabel = { if (it == FdInterestMode.QUARTERLY) "Quarterly Comp." else "Simple Interest" },
            onSelect = { interestMode = it; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border
        )

        if (tenureUnit == FdTenureUnit.DAYS) {
            NoticeBox(
                text = "Most Indian banks apply Simple Interest for short-term FDs under 181 days (6 months) and Quarterly Compounding for 6 months or longer.",
                accentColor = accent
            )
        }

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                principalStr = "100000"; rateStr = "7.0"; tenureUnit = FdTenureUnit.YEARS
                tenureStr = "5"; interestMode = FdInterestMode.QUARTERLY
                principalErr = null; rateErr = null; tenureErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Maturity Amount",
                value = Formatters.formatCurrency(r.maturityAmount),
                subtext = "${Formatters.formatShortIndian(r.maturityAmount)} • For ${r.tenureSummary}",
                accentColor = accent,
                badgeText = "APY ${Formatters.formatPercent(r.effectiveYieldPercent)}"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Principal Deposit",
                    value = Formatters.formatCurrency(r.principal),
                    subValue = Formatters.formatShortIndian(r.principal),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Interest Earned",
                    value = Formatters.formatCurrency(r.interestEarned),
                    subValue = Formatters.formatShortIndian(r.interestEarned),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Principal", firstValue = r.principal, firstColor = accent,
                secondLabel = "Interest", secondValue = r.interestEarned, secondColor = secondaryColor,
                borderColor = border
            )
        }

        FormulaBox(
            formulaTitle = "FD Formula Used",
            formulaText = "Quarterly Compounding: A = P × (1 + r / 400)^(4t)\nSimple Interest: A = P × (1 + r × t / 100)",
            explanation = "Time t is converted to years as: Days ÷ 365, Months ÷ 12, or Years directly. Effective Annual Yield (APY) reflects true yearly return with quarterly compounding.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. ULIP CALCULATOR (Yearly)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun UlipCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.ULIP
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFFF472B6) else Color(0xFFDB2777)

    var yearlyStr by remember { mutableStateOf("100000") }
    var rateStr by remember { mutableStateOf("10") }
    var pptStr by remember { mutableStateOf("10") }
    var ptStr by remember { mutableStateOf("15") }
    var chargesStr by remember { mutableStateOf("0") }

    var yearlyErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var pptErr by remember { mutableStateOf<String?>(null) }
    var ptErr by remember { mutableStateOf<String?>(null) }
    var chargesErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<UlipResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val yearly = yearlyStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val ppt = pptStr.toIntOrNull()
        val pt = ptStr.toIntOrNull()
        val charges = if (chargesStr.isBlank()) 0.0 else chargesStr.toDoubleOrNull()

        yearlyErr = if (yearly == null || yearly <= 0) "Enter a valid yearly premium (> 0)" else null
        rateErr = if (rate == null || rate < 0 || rate > 40) "Enter rate between 0% and 40%" else null
        pptErr = if (ppt == null || ppt < 1 || ppt > 50) "Enter PPT between 1 and 50 years" else null
        ptErr = when {
            pt == null || pt < 1 || pt > 60 -> "Enter PT between 1 and 60 years"
            ppt != null && pt < ppt -> "PT must be greater than or equal to PPT"
            else -> null
        }
        chargesErr = if (charges == null || charges < 0 || charges > 10) "Enter charges between 0% and 10%" else null

        if (yearlyErr == null && rateErr == null && pptErr == null && ptErr == null && chargesErr == null) {
            result = CalculatorEngine.calculateUlip(yearly!!, rate!!, ppt!!, pt!!, charges!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Yearly Investment (Premium)",
            value = yearlyStr,
            onValueChange = { yearlyStr = it; yearlyErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "100000", errorText = yearlyErr
        )
        InputBox(
            label = "Expected Annual Return Rate",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "10", errorText = rateErr
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "PPT (Pay Years)",
                    value = pptStr,
                    onValueChange = { pptStr = it; pptErr = null; ptErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "10", isDecimal = false, errorText = pptErr
                )
            }
            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "PT (Policy Term)",
                    value = ptStr,
                    onValueChange = { ptStr = it; ptErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "15", isDecimal = false, errorText = ptErr
                )
            }
        }
        InputBox(
            label = "Annual Charges / FMC (Optional)",
            value = chargesStr,
            onValueChange = { chargesStr = it; chargesErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "0", errorText = chargesErr,
            helperText = "Typical ULIP FMC is 0%–1.35% p.a. (leave 0 for gross return)",
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                yearlyStr = "100000"; rateStr = "10"; pptStr = "10"; ptStr = "15"; chargesStr = "0"
                yearlyErr = null; rateErr = null; pptErr = null; ptErr = null; chargesErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Estimated ULIP Maturity Value",
                value = Formatters.formatCurrency(r.maturityValue),
                subtext = "${Formatters.formatShortIndian(r.maturityValue)} • Net Growth ${Formatters.formatPercent(r.netReturnRate)} p.a.",
                accentColor = accent,
                badgeText = "PT ${r.ptYears} / PPT ${r.pptYears}"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Premium Paid",
                    value = Formatters.formatCurrency(r.totalInvested),
                    subValue = "${r.pptYears} yearly payments",
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Est. Wealth Gain",
                    value = Formatters.formatCurrency(r.estimatedReturns),
                    subValue = Formatters.formatShortIndian(r.estimatedReturns),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Invested", firstValue = r.totalInvested, firstColor = secondaryColor,
                secondLabel = "Returns", secondValue = r.estimatedReturns.coerceAtLeast(0.0), secondColor = accent,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Year-by-Year Fund Value (${r.schedule.size} Yrs)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Year", "Invested", "Gain", "Fund Val", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        row.label,
                        Formatters.formatShortIndian(row.invested),
                        Formatters.formatShortIndian(row.interest),
                        Formatters.formatShortIndian(row.balance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "ULIP Formula Used",
            formulaText = "Each Year y = 1..PT:\nIf y ≤ PPT: Balance += Yearly Premium\nBalance = Balance × (1 + (r − c) / 100)",
            explanation = "Where r = Expected Annual Return %, c = Annual Charges/FMC %. During years after PPT until PT, no new premium is added but existing fund keeps compounding.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. PPF CALCULATOR (Monthly / Yearly @ 7.1% p.a.)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PpfCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.PPF
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)

    var mode by remember { mutableStateOf(PpfMode.YEARLY) }
    var amountStr by remember { mutableStateOf("150000") }
    var rateStr by remember { mutableStateOf("7.1") }
    var rateLocked by remember { mutableStateOf(true) }
    var yearsStr by remember { mutableStateOf("15") }

    var amountErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var yearsErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<PpfResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val amount = amountStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val years = yearsStr.toIntOrNull()

        amountErr = if (amount == null || amount <= 0) "Enter a valid deposit amount (> 0)" else null
        rateErr = if (rate == null || rate <= 0 || rate > 20) "Enter rate between 0.1% and 20%" else null
        yearsErr = if (years == null || years < 15 || years > 50) "PPF tenure is 15 to 50 years" else null

        if (amountErr == null && rateErr == null && yearsErr == null) {
            result = CalculatorEngine.calculatePpf(amount!!, mode, years!!, rate!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        ChoiceBox(
            label = "Deposit Frequency (Monthly / Yearly)",
            options = PpfMode.entries,
            selected = mode,
            optionLabel = { it.label },
            onSelect = { newMode ->
                if (mode != newMode) {
                    val currentAmt = amountStr.toDoubleOrNull() ?: 0.0
                    amountStr = if (newMode == PpfMode.MONTHLY) {
                        val m = (currentAmt / 12.0).toLong().coerceAtLeast(500L)
                        m.toString()
                    } else {
                        val y = (currentAmt * 12.0).toLong().coerceAtLeast(500L)
                        y.toString()
                    }
                    mode = newMode
                    compute(false)
                }
            },
            accentColor = accent, boxBg = bg, borderColor = border
        )
        InputBox(
            label = if (mode == PpfMode.MONTHLY) "Monthly PPF Deposit" else "Yearly PPF Deposit",
            value = amountStr,
            onValueChange = { amountStr = it; amountErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹",
            placeholder = if (mode == PpfMode.MONTHLY) "12500" else "150000",
            helperText = if (mode == PpfMode.MONTHLY) "Max ₹12,500/month (₹1.5 Lakh/year)" else "Min ₹500 • Max ₹1,50,000/year",
            errorText = amountErr
        )
        InputBox(
            label = "Interest Rate (Compounded Yearly)",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "7.1", readOnly = rateLocked,
            errorText = rateErr,
            trailingAction = {
                FixedRateLockChip(rateLocked, accent) { rateLocked = !rateLocked }
            }
        )
        InputBox(
            label = "Investment Tenure",
            value = yearsStr,
            onValueChange = { yearsStr = it; yearsErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "Years", placeholder = "15", isDecimal = false,
            helperText = "Standard lock-in is 15 yrs (extendable in 5-yr blocks)",
            errorText = yearsErr, imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        result?.takeIf { it.exceedsAnnualLimit }?.let {
            NoticeBox(
                text = "Your annual deposit (${Formatters.formatCurrency(it.annualDeposit)}) exceeds the official PPF limit of ₹1,50,000 per financial year. Excess deposits do not earn interest in a real PPF account.",
                accentColor = accent, isWarning = true
            )
        }

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                mode = PpfMode.YEARLY; amountStr = "150000"; rateStr = "7.1"; rateLocked = true; yearsStr = "15"
                amountErr = null; rateErr = null; yearsErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "PPF Maturity Value (Tax-Free)",
                value = Formatters.formatCurrency(r.maturityValue),
                subtext = "${Formatters.formatShortIndian(r.maturityValue)} • After ${r.years} Years @ ${Formatters.formatPercent(r.annualRate, 1)}",
                accentColor = accent,
                badgeText = r.mode.label.uppercase()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Invested",
                    value = Formatters.formatCurrency(r.totalInvested),
                    subValue = Formatters.formatShortIndian(r.totalInvested),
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
                title = "FY-by-FY PPF Balance (${r.schedule.size} Yrs)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Year", "Invested", "Interest", "Balance", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        row.label,
                        Formatters.formatShortIndian(row.invested),
                        Formatters.formatShortIndian(row.interest),
                        Formatters.formatShortIndian(row.balance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "PPF Formula Used (7.1% p.a.)",
            formulaText = "Yearly: F = P × [((1 + r)ⁿ − 1) / r] × (1 + r)\nMonthly: Interest = Σ (Monthly Min. Bal × r / 12), credited yearly",
            explanation = "Assumes deposits are made on or before the 5th of each month (or April 5th for yearly mode) to earn maximum interest, compounded annually at the end of every financial year.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}
