package com.bankcalculator.app.logic

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object Formatters {
    private val indianSymbols = DecimalFormatSymbols(Locale("en", "IN"))

    fun formatCurrency(amount: Double, showDecimals: Boolean = false): String {
        if (!amount.isFinite()) return "₹0"
        val isNegative = amount < 0
        val absValue = abs(amount)
        val formatted = if (showDecimals) {
            formatIndianNumber(absValue, 2)
        } else {
            formatIndianInteger(absValue.roundToLong())
        }
        return if (isNegative) "-₹$formatted" else "₹$formatted"
    }

    fun formatCurrencySigned(amount: Double): String {
        if (!amount.isFinite()) return "₹0"
        return if (amount > 0) {
            "+${formatCurrency(amount)}"
        } else {
            formatCurrency(amount)
        }
    }

    fun formatPercent(value: Double, decimals: Int = 2): String {
        if (!value.isFinite()) return "0.00%"
        val pattern = "0." + "0".repeat(decimals)
        val df = DecimalFormat(pattern, indianSymbols)
        return "${df.format(value)}%"
    }

    fun formatShortIndian(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_00_00_000.0 -> {
                val cr = absVal / 1_00_00_000.0
                "${sign}₹${DecimalFormat("0.##", indianSymbols).format(cr)} Cr"
            }
            absVal >= 1_00_000.0 -> {
                val lakh = absVal / 1_00_000.0
                "${sign}₹${DecimalFormat("0.##", indianSymbols).format(lakh)} Lakh"
            }
            absVal >= 1_000.0 -> {
                val k = absVal / 1_000.0
                "${sign}₹${DecimalFormat("0.##", indianSymbols).format(k)} K"
            }
            else -> formatCurrency(amount)
        }
    }

    fun formatIndianInteger(value: Long): String {
        val str = value.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val rest = str.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in rest.length - 1 downTo 0) {
            sb.append(rest[i])
            count++
            if (count == 2 && i != 0) {
                sb.append(',')
                count = 0
            }
        }
        return "${sb.reverse()},$lastThree"
    }

    private fun formatIndianNumber(value: Double, decimals: Int): String {
        val scale = Math.pow(10.0, decimals.toDouble())
        val rounded = (value * scale).roundToLong()
        val intPart = rounded / scale.toLong()
        val fracPart = (rounded % scale.toLong()).toString().padStart(decimals, '0')
        return "${formatIndianInteger(intPart)}.$fracPart"
    }
}
