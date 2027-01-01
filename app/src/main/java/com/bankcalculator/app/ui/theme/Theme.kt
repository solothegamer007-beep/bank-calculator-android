package com.bankcalculator.app.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class CalculatorType(
    val id: String,
    val shortTitle: String,
    val fullTitle: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val lightPrimary: Color,
    val lightBg: Color,
    val lightCardTint: Color,
    val lightBorder: Color,
    val lightOnBadge: Color,
    val darkPrimary: Color,
    val darkBg: Color,
    val darkCardTint: Color,
    val darkBorder: Color
) {
    SIP(
        id = "sip",
        shortTitle = "SIP",
        fullTitle = "SIP Calculator",
        subtitle = "Monthly wealth growth",
        badge = "MONTHLY",
        icon = Icons.AutoMirrored.Rounded.TrendingUp,
        lightPrimary = Color(0xFF059669),
        lightBg = Color(0xFFECFDF5),
        lightCardTint = Color(0xFFD1FAE5),
        lightBorder = Color(0xFF6EE7B7),
        lightOnBadge = Color(0xFF065F46),
        darkPrimary = Color(0xFF34D399),
        darkBg = Color(0xFF06281E),
        darkCardTint = Color(0xFF0A3A2B),
        darkBorder = Color(0xFF0F5E46)
    ),
    FD(
        id = "fd",
        shortTitle = "FD",
        fullTitle = "FD Calculator",
        subtitle = "Days, Months & Years",
        badge = "FIXED",
        icon = Icons.Rounded.AccountBalance,
        lightPrimary = Color(0xFF2563EB),
        lightBg = Color(0xFFEFF6FF),
        lightCardTint = Color(0xFFDBEAFE),
        lightBorder = Color(0xFF93C5FD),
        lightOnBadge = Color(0xFF1E40AF),
        darkPrimary = Color(0xFF60A5FA),
        darkBg = Color(0xFF0D1D3B),
        darkCardTint = Color(0xFF122851),
        darkBorder = Color(0xFF1D4ED8)
    ),
    ULIP(
        id = "ulip",
        shortTitle = "ULIP",
        fullTitle = "ULIP Calculator",
        subtitle = "Yearly investment plan",
        badge = "YEARLY",
        icon = Icons.Rounded.Shield,
        lightPrimary = Color(0xFF7C3AED),
        lightBg = Color(0xFFF5F3FF),
        lightCardTint = Color(0xFFEDE9FE),
        lightBorder = Color(0xFFC4B5FD),
        lightOnBadge = Color(0xFF5B21B6),
        darkPrimary = Color(0xFFA78BFA),
        darkBg = Color(0xFF1F133A),
        darkCardTint = Color(0xFF2B1A4F),
        darkBorder = Color(0xFF5B21B6)
    ),
    PPF(
        id = "ppf",
        shortTitle = "PPF",
        fullTitle = "PPF Calculator",
        subtitle = "Monthly / Yearly • 7.1%",
        badge = "7.1% P.A.",
        icon = Icons.Rounded.Savings,
        lightPrimary = Color(0xFFD97706),
        lightBg = Color(0xFFFFFBEB),
        lightCardTint = Color(0xFFFEF3C7),
        lightBorder = Color(0xFFFCD34D),
        lightOnBadge = Color(0xFF92400E),
        darkPrimary = Color(0xFFFBBF24),
        darkBg = Color(0xFF2D1C06),
        darkCardTint = Color(0xFF3E270A),
        darkBorder = Color(0xFF92400E)
    ),
    SSY(
        id = "ssy",
        shortTitle = "SSY",
        fullTitle = "SSY Calculator",
        subtitle = "Girl age • 8.2% yearly",
        badge = "8.2% P.A.",
        icon = Icons.Rounded.ChildCare,
        lightPrimary = Color(0xFFDB2777),
        lightBg = Color(0xFFFDF2F8),
        lightCardTint = Color(0xFFFCE7F3),
        lightBorder = Color(0xFFF9A8D4),
        lightOnBadge = Color(0xFF9D174D),
        darkPrimary = Color(0xFFF472B6),
        darkBg = Color(0xFF310D20),
        darkCardTint = Color(0xFF45132D),
        darkBorder = Color(0xFF9D174D)
    ),
    EMI(
        id = "emi",
        shortTitle = "EMI",
        fullTitle = "EMI Calculator",
        subtitle = "Loan monthly payment",
        badge = "LOAN",
        icon = Icons.Rounded.Calculate,
        lightPrimary = Color(0xFFEA580C),
        lightBg = Color(0xFFFFF7ED),
        lightCardTint = Color(0xFFFFEDD5),
        lightBorder = Color(0xFFFDBA74),
        lightOnBadge = Color(0xFF9A3412),
        darkPrimary = Color(0xFFFB923C),
        darkBg = Color(0xFF2E1408),
        darkCardTint = Color(0xFF431C0B),
        darkBorder = Color(0xFF9A3412)
    ),
    IRR(
        id = "irr",
        shortTitle = "IRR",
        fullTitle = "IRR Calculator",
        subtitle = "Insurance return (PT/PPT)",
        badge = "POLICY",
        icon = Icons.Rounded.Insights,
        lightPrimary = Color(0xFF4F46E5),
        lightBg = Color(0xFFEEF2FF),
        lightCardTint = Color(0xFFE0E7FF),
        lightBorder = Color(0xFFA5B4FC),
        lightOnBadge = Color(0xFF3730A3),
        darkPrimary = Color(0xFF818CF8),
        darkBg = Color(0xFF16163B),
        darkCardTint = Color(0xFF1F1F52),
        darkBorder = Color(0xFF3730A3)
    ),
    SCSS(
        id = "scss",
        shortTitle = "SCSS",
        fullTitle = "SCSS Calculator",
        subtitle = "Quarterly payout • 8.2%",
        badge = "8.2% QTR",
        icon = Icons.Rounded.Elderly,
        lightPrimary = Color(0xFF0891B2),
        lightBg = Color(0xFFECFEFF),
        lightCardTint = Color(0xFFCFFAFE),
        lightBorder = Color(0xFF67E8F9),
        lightOnBadge = Color(0xFF155E75),
        darkPrimary = Color(0xFF22D3EE),
        darkBg = Color(0xFF08262E),
        darkCardTint = Color(0xFF0D3742),
        darkBorder = Color(0xFF155E75)
    );

    fun primary(isDark: Boolean): Color = if (isDark) darkPrimary else lightPrimary
    fun boxBg(isDark: Boolean): Color = if (isDark) darkBg else lightBg
    fun cardTint(isDark: Boolean): Color = if (isDark) darkCardTint else lightCardTint
    fun border(isDark: Boolean): Color = if (isDark) darkBorder else lightBorder
    fun badgeText(isDark: Boolean): Color = if (isDark) darkPrimary else lightOnBadge
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    onPrimary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1120),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131C31),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun BankCalculatorTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
