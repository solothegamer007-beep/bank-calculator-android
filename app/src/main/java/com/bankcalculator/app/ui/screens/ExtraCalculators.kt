package com.bankcalculator.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bankcalculator.app.logic.ApyFrequency
import com.bankcalculator.app.logic.ApyResult
import com.bankcalculator.app.logic.CalculatorEngine
import com.bankcalculator.app.logic.Formatters
import com.bankcalculator.app.logic.KvpResult
import com.bankcalculator.app.logic.MisResult
import com.bankcalculator.app.logic.MisTenureUnit
import com.bankcalculator.app.logic.NpsResult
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
import kotlin.math.roundToInt

// ─────────────────────────────────────────────────────────────────────────────
// 9. MIS CALCULATOR (Days, Months, Yearly — Monthly Payout)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MisCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.MIS
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    var principalStr by remember { mutableStateOf("900000") }
    var rateStr by remember { mutableStateOf("7.4") }
    var tenureUnit by remember { mutableStateOf(MisTenureUnit.YEARS) }
    var tenureStr by remember { mutableStateOf("5") }

    var principalErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var tenureErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<MisResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val principal = principalStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val tenure = tenureStr.toDoubleOrNull()

        principalErr = if (principal == null || principal <= 0) "Enter a valid deposit amount (> 0)" else null
        rateErr = if (rate == null || rate <= 0 || rate > 25) "Enter rate between 0.1% and 25%" else null
        tenureErr = when {
            tenure == null || tenure <= 0 -> "Enter a valid tenure (> 0)"
            tenureUnit == MisTenureUnit.DAYS && tenure > 18250 -> "Max 18,250 days (~50 yrs)"
            tenureUnit == MisTenureUnit.MONTHS && tenure > 600 -> "Max 600 months (50 yrs)"
            tenureUnit == MisTenureUnit.YEARS && tenure > 50 -> "Max 50 years"
            else -> null
        }

        if (principalErr == null && rateErr == null && tenureErr == null) {
            result = CalculatorEngine.calculateMis(principal!!, rate!!, tenure!!, tenureUnit)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Investment Amount (Principal)",
            value = principalStr,
            onValueChange = { principalStr = it; principalErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "900000",
            helperText = "Post Office MIS limit: ₹9L (Single) • ₹15L (Joint)",
            errorText = principalErr
        )
        InputBox(
            label = "Annual Interest Rate",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "7.4",
            helperText = "Current Post Office MIS rate is 7.4% (editable for banks)",
            errorText = rateErr
        )
        ChoiceBox(
            label = "Select Tenure Unit (Days / Months / Yearly)",
            options = MisTenureUnit.entries,
            selected = tenureUnit,
            optionLabel = { it.label },
            onSelect = { newUnit ->
                if (tenureUnit != newUnit) {
                    tenureUnit = newUnit
                    tenureStr = when (newUnit) {
                        MisTenureUnit.DAYS -> "365"
                        MisTenureUnit.MONTHS -> "60"
                        MisTenureUnit.YEARS -> "5"
                    }
                    compute(false)
                }
            },
            accentColor = accent, boxBg = bg, borderColor = border
        )
        InputBox(
            label = "MIS Tenure (${tenureUnit.label})",
            value = tenureStr,
            onValueChange = { tenureStr = it; tenureErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = tenureUnit.label,
            placeholder = when (tenureUnit) {
                MisTenureUnit.DAYS -> "365"
                MisTenureUnit.MONTHS -> "60"
                MisTenureUnit.YEARS -> "5"
            },
            isDecimal = tenureUnit == MisTenureUnit.YEARS,
            errorText = tenureErr,
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        result?.let { r ->
            if (r.exceedsJointLimit) {
                NoticeBox(
                    text = "Your deposit exceeds the official Post Office MIS limit (₹9L single / ₹15L joint). Bank MIS plans may allow higher limits.",
                    accentColor = accent, isWarning = true
                )
            } else if (r.exceedsSingleLimit) {
                NoticeBox(
                    text = "Note: Above ₹9,00,000 requires a Joint Account under Post Office MIS rules (max ₹15,00,000).",
                    accentColor = accent
                )
            }
        }

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                principalStr = "900000"; rateStr = "7.4"; tenureUnit = MisTenureUnit.YEARS; tenureStr = "5"
                principalErr = null; rateErr = null; tenureErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Monthly Income Payout",
                value = Formatters.formatCurrency(r.monthlyIncome, showDecimals = true),
                subtext = "Paid every month • Tenure: ${r.tenureSummary}",
                accentColor = accent,
                badgeText = "PER MONTH"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Yearly Income",
                    value = Formatters.formatCurrency(r.yearlyIncome),
                    subValue = "12 monthly payouts",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Total Interest",
                    value = Formatters.formatCurrency(r.totalInterest),
                    subValue = Formatters.formatShortIndian(r.totalInterest),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Principal Returned",
                    value = Formatters.formatCurrency(r.principal),
                    subValue = "Returned at maturity",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Total Received",
                    value = Formatters.formatCurrency(r.totalAmountReceived),
                    subValue = Formatters.formatShortIndian(r.totalAmountReceived),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Principal", firstValue = r.principal, firstColor = accent,
                secondLabel = "Interest", secondValue = r.totalInterest, secondColor = secondaryColor,
                borderColor = border
            )
        }

        FormulaBox(
            formulaTitle = "MIS Formula Used",
            formulaText = "Monthly Payout = (P × r / 100) ÷ 12\nTotal Interest = (P × r / 100) × t\nTotal Received = P + Total Interest",
            explanation = "Time t is converted to years as Days ÷ 365, Months ÷ 12, or Years directly. Interest is paid out monthly (non-compounding) and Principal is returned at maturity.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 10. KVP CALCULATOR (7.5% p.a. for 115 Months)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun KvpCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.KVP
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)

    var principalStr by remember { mutableStateOf("100000") }
    var rateStr by remember { mutableStateOf("7.5") }
    var monthsStr by remember { mutableStateOf("115") }
    var rateLocked by remember { mutableStateOf(true) }
    var monthsLocked by remember { mutableStateOf(true) }

    var principalErr by remember { mutableStateOf<String?>(null) }
    var rateErr by remember { mutableStateOf<String?>(null) }
    var monthsErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<KvpResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val principal = principalStr.toDoubleOrNull()
        val rate = rateStr.toDoubleOrNull()
        val months = monthsStr.toIntOrNull()

        principalErr = if (principal == null || principal <= 0) "Enter a valid investment (> 0)" else null
        rateErr = if (rate == null || rate <= 0 || rate > 25) "Enter rate between 0.1% and 25%" else null
        monthsErr = if (months == null || months < 1 || months > 600) "Enter tenure between 1 and 600 months" else null

        if (principalErr == null && rateErr == null && monthsErr == null) {
            result = CalculatorEngine.calculateKvp(principal!!, rate!!, months!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Investment Amount (Principal)",
            value = principalStr,
            onValueChange = { principalStr = it; principalErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "100000",
            helperText = "Min ₹1,000 (in multiples of ₹100) • No maximum limit",
            errorText = principalErr
        )
        InputBox(
            label = "Interest Rate (Compounded Annually)",
            value = rateStr,
            onValueChange = { rateStr = it; rateErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "7.5", readOnly = rateLocked,
            errorText = rateErr,
            trailingAction = {
                FixedRateLockChip(rateLocked, accent) { rateLocked = !rateLocked }
            }
        )
        InputBox(
            label = "Maturity Period (Months)",
            value = monthsStr,
            onValueChange = { monthsStr = it; monthsErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "Months", placeholder = "115", isDecimal = false, readOnly = monthsLocked,
            helperText = "Official KVP tenure: 115 months (9 Years 7 Months)",
            errorText = monthsErr,
            trailingAction = {
                FixedRateLockChip(monthsLocked, accent) { monthsLocked = !monthsLocked }
            },
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                principalStr = "100000"; rateStr = "7.5"; monthsStr = "115"
                rateLocked = true; monthsLocked = true
                principalErr = null; rateErr = null; monthsErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "KVP Maturity Amount",
                value = Formatters.formatCurrency(r.maturityAmount),
                subtext = "${Formatters.formatShortIndian(r.maturityAmount)} • In ${r.tenureText} (${r.tenureMonths} months)",
                accentColor = accent,
                badgeText = "${"%.2f".format(r.multiple)}x RETURN"
            )
            NoticeBox(
                text = "Kisan Vikas Patra doubles your money in 115 months (9 yrs 7 mos) at 7.5% p.a. compounded annually.",
                accentColor = accent
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Principal Invested",
                    value = Formatters.formatCurrency(r.principal),
                    subValue = Formatters.formatShortIndian(r.principal),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Interest Earned",
                    value = Formatters.formatCurrency(r.totalInterest),
                    subValue = Formatters.formatShortIndian(r.totalInterest),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Principal", firstValue = r.principal, firstColor = secondaryColor,
                secondLabel = "Interest", secondValue = r.totalInterest, secondColor = accent,
                borderColor = border
            )
            ExpandableScheduleBox(
                title = "Yearly Compounding Schedule (${r.tenureMonths} Mos)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Period", "Principal", "Interest", "Balance", isHeader = true, accentColor = accent)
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
            formulaTitle = "KVP Formula Used (7.5% • 115 Months)",
            formulaText = "Maturity = P × (1 + r / 100)^(m / 12)",
            explanation = "Where P = Investment Amount, r = 7.5% annual compounding rate, m = 115 months (9.5833 years). (1.075)^(115/12) ≈ 1.9995 ≈ 2× doubling your investment.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 11. APY CALCULATOR (Atal Pension Yojana — Official PFRDA Chart, Age 18–40)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ApyCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.APY
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)
    val secondaryColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var ageStr by remember { mutableStateOf("25") }
    var pensionSlab by remember { mutableStateOf(5000) }
    var frequency by remember { mutableStateOf(ApyFrequency.MONTHLY) }
    var ageErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<ApyResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val age = ageStr.toIntOrNull()
        ageErr = if (age == null || age < 18 || age > 40) "APY joining age must be between 18 and 40 years" else null
        if (ageErr == null) {
            result = CalculatorEngine.calculateApy(age!!, pensionSlab, frequency)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    val sliderAge = (ageStr.toIntOrNull() ?: 25).coerceIn(18, 40)

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        // Joining Age Box with Slider
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = bg,
            border = BorderStroke(1.2.dp, if (ageErr != null) Color(0xFFDC2626) else border)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Joining Age (18 – 40 Years)",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        color = accent
                    )
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$sliderAge Yrs",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = sliderAge.toFloat(),
                    onValueChange = {
                        ageStr = it.roundToInt().toString()
                        ageErr = null
                        compute(false)
                    },
                    valueRange = 18f..40f,
                    steps = 21,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = border
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("18 yrs (42y pay)", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("40 yrs (20y pay)", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                InputBox(
                    label = "Or type exact age",
                    value = ageStr,
                    onValueChange = { ageStr = it; ageErr = null; compute(false) },
                    accentColor = accent, boxBg = MaterialTheme.colorScheme.surface, borderColor = border,
                    suffix = "Years", placeholder = "25", isDecimal = false, errorText = ageErr,
                    imeAction = ImeAction.Done, onImeDone = { compute(true) }
                )
            }
        }

        // Guaranteed Pension Slab Box (₹1,000 – ₹5,000)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = bg,
            border = BorderStroke(1.2.dp, border)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                Text(
                    text = "Desired Guaranteed Monthly Pension (From Age 60)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = accent
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1000, 2000, 3000, 4000, 5000).forEach { slab ->
                        val isSelected = slab == pensionSlab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { pensionSlab = slab; compute(false) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) accent else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = "₹${slab / 1000}K",
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        ChoiceBox(
            label = "Contribution Frequency",
            options = ApyFrequency.entries,
            selected = frequency,
            optionLabel = { it.label },
            onSelect = { frequency = it; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                ageStr = "25"; pensionSlab = 5000; frequency = ApyFrequency.MONTHLY; ageErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "${r.frequency.label} Contribution Needed",
                value = Formatters.formatCurrency(r.periodicContribution.toDouble()),
                subtext = "For ${r.contributionYears} yrs (till age 60) → ${Formatters.formatCurrency(r.pensionSlab.toDouble())}/month pension",
                accentColor = accent,
                badgeText = "AGE ${r.joiningAge} → 60"
            )
            if (r.frequency != ApyFrequency.MONTHLY) {
                NoticeBox(
                    text = "Official PFRDA chart specifies Monthly contribution (${Formatters.formatCurrency(r.monthlyContribution.toDouble())}/mo). ${r.frequency.label} value shown is ×${r.frequency.multiplier}; confirm exact auto-debit amount with your bank.",
                    accentColor = accent
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Paid (Till 60)",
                    value = Formatters.formatCurrency(r.totalContribution.toDouble()),
                    subValue = "${r.totalMonths} monthly debits",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Nominee Corpus",
                    value = Formatters.formatCurrency(r.indicativeCorpus.toDouble()),
                    subValue = Formatters.formatShortIndian(r.indicativeCorpus.toDouble()),
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Pension / Month",
                    value = Formatters.formatCurrency(r.pensionSlab.toDouble()),
                    subValue = "Lifelong (then spouse)",
                    accentColor = secondaryColor, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Pension / Year",
                    value = Formatters.formatCurrency(r.pensionPerYear.toDouble()),
                    subValue = "Guaranteed by GoI",
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Your Contribution",
                firstValue = r.totalContribution.toDouble(),
                firstColor = accent,
                secondLabel = "Indicative Corpus",
                secondValue = (r.indicativeCorpus - r.totalContribution).coerceAtLeast(0L).toDouble(),
                secondColor = secondaryColor,
                borderColor = border
            )

            // Expandable Full Official PFRDA APY Chart (Ages 18–40)
            ExpandableScheduleBox(
                title = "Full PFRDA APY Chart (Age 18–40)",
                accentColor = accent, borderColor = border
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accent.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                ) {
                    val hdr = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
                    Text("Age", style = hdr, modifier = Modifier.weight(0.6f))
                    Text("Yrs", style = hdr, modifier = Modifier.weight(0.55f), textAlign = TextAlign.Center)
                    Text("₹1K", style = hdr, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                    Text("₹2K", style = hdr, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                    Text("₹3K", style = hdr, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                    Text("₹4K", style = hdr, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                    Text("₹5K", style = hdr, modifier = Modifier.weight(0.85f), textAlign = TextAlign.End)
                }
                CalculatorEngine.APY_CHART.forEach { row ->
                    val isCurrent = row.joiningAge == r.joiningAge
                    val rowStyle = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isCurrent) accent.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable {
                                ageStr = row.joiningAge.toString()
                                ageErr = null
                                compute(false)
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        Text("${row.joiningAge}", style = rowStyle, modifier = Modifier.weight(0.6f))
                        Text("${row.contributionYears}", style = rowStyle, modifier = Modifier.weight(0.55f), textAlign = TextAlign.Center)
                        Text("${row.pension1000}", style = rowStyle, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                        Text("${row.pension2000}", style = rowStyle, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                        Text("${row.pension3000}", style = rowStyle, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                        Text("${row.pension4000}", style = rowStyle, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                        Text("${row.pension5000}", style = rowStyle, modifier = Modifier.weight(0.85f), textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "APY Official Rules (PFRDA)",
            formulaText = "Entry Age: 18–40 yrs • Pension Starts: Age 60\nContribution Years = 60 − Joining Age\nIndicative Nominee Corpus: ₹1.7L / ₹3.4L / ₹5.1L / ₹6.8L / ₹8.5L",
            explanation = "1) Guaranteed lifelong pension to subscriber from age 60.\n2) Same pension continues to spouse after subscriber's demise.\n3) Full accumulated corpus returned to nominee after both.\n4) From 1 Oct 2022, income-tax payers are not eligible to open new APY accounts.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 12. NPS CALCULATOR (Average ROI • 100% Annuity vs 60% Withdrawal / 40% Annuity)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun NpsCalculatorScreen(isDark: Boolean, onBack: () -> Unit) {
    val type = CalculatorType.NPS
    val accent = type.primary(isDark)
    val bg = type.boxBg(isDark)
    val border = type.border(isDark)

    // Distinct colors for Option 1 (100% Annuity) & Option 2 (60% Withdrawal)
    val opt1Color = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val opt1Bg = if (isDark) Color(0xFF06281E) else Color(0xFFECFDF5)
    val opt1Border = if (isDark) Color(0xFF0F5E46) else Color(0xFF6EE7B7)

    val opt2Color = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val opt2Bg = if (isDark) Color(0xFF2D1C06) else Color(0xFFFFFBEB)
    val opt2Border = if (isDark) Color(0xFF92400E) else Color(0xFFFCD34D)

    var monthlyStr by remember { mutableStateOf("5000") }
    var currentAgeStr by remember { mutableStateOf("30") }
    var retireAgeStr by remember { mutableStateOf("60") }
    var roiStr by remember { mutableStateOf("10") }
    var annuityRateStr by remember { mutableStateOf("6") }

    var monthlyErr by remember { mutableStateOf<String?>(null) }
    var currentAgeErr by remember { mutableStateOf<String?>(null) }
    var retireAgeErr by remember { mutableStateOf<String?>(null) }
    var roiErr by remember { mutableStateOf<String?>(null) }
    var annuityErr by remember { mutableStateOf<String?>(null) }

    var result by remember { mutableStateOf<NpsResult?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun compute(scrollToResult: Boolean) {
        val monthly = monthlyStr.toDoubleOrNull()
        val curAge = currentAgeStr.toIntOrNull()
        val retAge = retireAgeStr.toIntOrNull()
        val roi = roiStr.toDoubleOrNull()
        val annuity = annuityRateStr.toDoubleOrNull()

        monthlyErr = if (monthly == null || monthly <= 0) "Enter valid monthly contribution (> 0)" else null
        currentAgeErr = if (curAge == null || curAge < 18 || curAge > 69) "Age must be 18 to 69" else null
        retireAgeErr = when {
            retAge == null || retAge < 19 || retAge > 75 -> "Retirement age: 19 to 75"
            curAge != null && retAge <= curAge -> "Must be > current age ($curAge)"
            else -> null
        }
        roiErr = if (roi == null || roi < 0 || roi > 30) "Enter ROI between 0% and 30%" else null
        annuityErr = if (annuity == null || annuity <= 0 || annuity > 20) "Enter annuity rate (0.1%–20%)" else null

        if (monthlyErr == null && currentAgeErr == null && retireAgeErr == null && roiErr == null && annuityErr == null) {
            result = CalculatorEngine.calculateNps(monthly!!, curAge!!, retAge!!, roi!!, annuity!!)
            if (scrollToResult) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
    }

    LaunchedEffect(Unit) { compute(false) }

    CalculatorScaffold(type, isDark, onBack, scrollState) {
        InputBox(
            label = "Monthly NPS Contribution",
            value = monthlyStr,
            onValueChange = { monthlyStr = it; monthlyErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            prefix = "₹", placeholder = "5000", errorText = monthlyErr
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "Current Age",
                    value = currentAgeStr,
                    onValueChange = { currentAgeStr = it; currentAgeErr = null; retireAgeErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "30", isDecimal = false, errorText = currentAgeErr
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                InputBox(
                    label = "Retirement Age",
                    value = retireAgeStr,
                    onValueChange = { retireAgeStr = it; retireAgeErr = null; compute(false) },
                    accentColor = accent, boxBg = bg, borderColor = border,
                    suffix = "Yrs", placeholder = "60", isDecimal = false, errorText = retireAgeErr
                )
            }
        }
        InputBox(
            label = "Expected NPS Average ROI",
            value = roiStr,
            onValueChange = { roiStr = it; roiErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "10",
            helperText = "Quick preset below: Conservative 8% • Balanced 10% • Aggressive 12%",
            errorText = roiErr
        )
        // Quick ROI preset pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("8" to "8% Debt", "10" to "10% Avg", "12" to "12% Equity").forEach { (rate, label) ->
                val selected = roiStr == rate
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { roiStr = rate; roiErr = null; compute(false) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) accent else bg,
                    border = BorderStroke(1.dp, if (selected) accent else border)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                        color = if (selected) Color.White else accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
        InputBox(
            label = "Expected Annuity Rate (For Monthly Pension)",
            value = annuityRateStr,
            onValueChange = { annuityRateStr = it; annuityErr = null; compute(false) },
            accentColor = accent, boxBg = bg, borderColor = border,
            suffix = "% p.a.", placeholder = "6",
            helperText = "Typical Indian NPS annuity return is ~6% p.a.",
            errorText = annuityErr,
            imeAction = ImeAction.Done, onImeDone = { compute(true) }
        )

        ActionButtonsRow(
            accentColor = accent,
            onCalculate = { compute(true) },
            onReset = {
                monthlyStr = "5000"; currentAgeStr = "30"; retireAgeStr = "60"
                roiStr = "10"; annuityRateStr = "6"
                monthlyErr = null; currentAgeErr = null; retireAgeErr = null; roiErr = null; annuityErr = null
                compute(false)
            }
        )

        result?.let { r ->
            ResultHeroBox(
                label = "Total NPS Corpus at Age ${r.retirementAge}",
                value = Formatters.formatCurrency(r.totalCorpus),
                subtext = "${Formatters.formatShortIndian(r.totalCorpus)} • Over ${r.investmentYears} yrs @ ${Formatters.formatPercent(r.roiPercent, 1)} ROI",
                accentColor = accent,
                badgeText = "${r.totalMonths} MONTHS"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniBox(
                    label = "Total Invested",
                    value = Formatters.formatCurrency(r.totalInvested),
                    subValue = Formatters.formatShortIndian(r.totalInvested),
                    accentColor = opt1Color, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniBox(
                    label = "Wealth Gained",
                    value = Formatters.formatCurrency(r.estimatedGain),
                    subValue = Formatters.formatShortIndian(r.estimatedGain),
                    accentColor = accent, boxBg = bg, borderColor = border,
                    modifier = Modifier.weight(1f)
                )
            }
            ProportionBarBox(
                firstLabel = "Invested", firstValue = r.totalInvested, firstColor = opt1Color,
                secondLabel = "Returns", secondValue = r.estimatedGain, secondColor = accent,
                borderColor = border
            )

            // ── OPTION 1: WITHOUT WITHDRAWAL (100% ANNUITY) ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = opt1Bg,
                border = BorderStroke(1.5.dp, opt1Border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1. WITHOUT WITHDRAWAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = opt1Color
                        )
                        Surface(
                            color = opt1Color.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "100% ANNUITY",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = opt1Color,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${Formatters.formatCurrency(r.pensionWithoutWithdrawal)} / month",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = opt1Color
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Withdrawal Value: ₹0  •  Full Corpus (${Formatters.formatShortIndian(r.totalCorpus)}) used for pension @ ${Formatters.formatPercent(r.annuityRatePercent, 1)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── OPTION 2: AFTER 60% WITHDRAWAL (40% ANNUITY) ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = opt2Bg,
                border = BorderStroke(1.5.dp, opt2Border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. AFTER 60% WITHDRAWAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = opt2Color
                        )
                        Surface(
                            color = opt2Color.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "60% + 40%",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = opt2Color,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, opt2Border)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "60% Withdrawal (Cash)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = Formatters.formatCurrency(r.withdrawal60Percent),
                                    style = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold, color = opt2Color)
                                )
                                Text(
                                    text = Formatters.formatShortIndian(r.withdrawal60Percent),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, opt2Border)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Pension / Month (40%)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = Formatters.formatCurrency(r.pensionAfter60Withdrawal),
                                    style = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold, color = opt2Color)
                                )
                                Text(
                                    text = "On ${Formatters.formatShortIndian(r.annuity40Percent)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Under NPS rules, up to 60% of the corpus can be withdrawn tax-free as a lump sum; the remaining 40% buys a lifelong annuity pension.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ExpandableScheduleBox(
                title = "Year-by-Year Corpus Growth (${r.schedule.size} Yrs)",
                accentColor = accent, borderColor = border
            ) {
                ScheduleRowText("Age", "Invested", "Gain", "Corpus", isHeader = true, accentColor = accent)
                r.schedule.forEach { row ->
                    ScheduleRowText(
                        row.label.replace("Age ", "") + "y",
                        Formatters.formatShortIndian(row.invested),
                        Formatters.formatShortIndian(row.interest),
                        Formatters.formatShortIndian(row.balance)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        }

        FormulaBox(
            formulaTitle = "NPS Formula Used",
            formulaText = "Corpus = P × [((1 + i)ⁿ − 1) / i] × (1 + i)\nOpt 1 Pension = (Corpus × Annuity%) ÷ 12\nOpt 2 Cash = 60% × Corpus | Pension = (40% × Corpus × Annuity%) ÷ 12",
            explanation = "Where P = Monthly NPS Contribution, i = Avg ROI / (12 × 100), n = (Retirement Age − Current Age) × 12.",
            accentColor = accent, borderColor = border
        )
        Spacer(Modifier.height(12.dp))
    }
}
