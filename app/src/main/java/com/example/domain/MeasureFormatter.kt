package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object MeasureFormatter {
  private val localeEs = Locale("es", "AR")
  private val symbols =
    DecimalFormatSymbols(localeEs).apply {
      groupingSeparator = '.'
      decimalSeparator = ','
    }

  private val intFormat = DecimalFormat("#,##0", symbols)
  private val oneDecFormat = DecimalFormat("#,##0.#", symbols)
  private val twoDecFormat = DecimalFormat("#,##0.##", symbols)
  private val monthFormat = SimpleDateFormat("MMMM yyyy", localeEs)
  private val dateFormat = SimpleDateFormat("dd MMM yyyy", localeEs)

  fun formatLiters(liters: Int): String = "${intFormat.format(liters)} L"

  fun formatCubicMeters(m3: Double): String = "${oneDecFormat.format(m3)} m³"

  fun formatCurrency(amount: Double): String {
    val rounded = amount.roundToInt()
    return "$ ${intFormat.format(rounded)}"
  }

  fun formatQuantity(amount: Double, unit: ProductUnit): String {
    if (amount <= 0.0) return "0 ${unit.shortLabel}"
    return if (amount >= 1000.0) {
      val converted = amount / unit.conversionFactor
      "${twoDecFormat.format(converted)} ${unit.largeLabel}"
    } else {
      "${intFormat.format(amount.roundToInt())} ${unit.shortLabel}"
    }
  }

  fun formatDoseExact(amount: Double, unit: ProductUnit): String {
    if (amount <= 0.0) return "0 ${unit.shortLabel}"
    return if (amount >= 2000.0) {
      "${twoDecFormat.format(amount / 1000.0)} ${unit.largeLabel}"
    } else {
      "${intFormat.format(amount.roundToInt())} ${unit.shortLabel}"
    }
  }

  /**
   * 1 taza = 250 g o 250 ml
   * 1 cucharada = 15 g o 15 ml
   */
  fun formatHouseholdMeasure(amount: Double): String {
    if (amount <= 0.0) return ""
    if (amount < 62.5) {
      val spoons = (amount / 15.0 * 2.0).roundToInt() / 2.0
      val safeSpoons = spoons.coerceAtLeast(0.5)
      return when (safeSpoons) {
        0.5 -> "≈ 1/2 cucharada"
        1.0 -> "≈ 1 cucharada"
        1.5 -> "≈ 1 cucharada y media"
        else -> {
          val text =
            if (safeSpoons % 1.0 == 0.0) {
              safeSpoons.toInt().toString()
            } else {
              "${safeSpoons.toInt()} y media"
            }
          "≈ $text cucharadas"
        }
      }
    }

    val rawCups = amount / 250.0
    val quarterSteps = (rawCups * 4.0).roundToInt().coerceAtLeast(1)
    val whole = quarterSteps / 4
    val rem = quarterSteps % 4

    return when {
      whole == 0 && rem == 1 -> "≈ 1/4 taza"
      whole == 0 && rem == 2 -> "≈ 1/2 taza"
      whole == 0 && rem == 3 -> "≈ 3/4 taza"
      whole == 1 && rem == 0 -> "≈ 1 taza"
      whole == 1 && rem == 1 -> "≈ 1 taza y 1/4"
      whole == 1 && rem == 2 -> "≈ 1 taza y media"
      whole == 1 && rem == 3 -> "≈ 1 taza y 3/4"
      rem == 0 -> "≈ $whole tazas"
      rem == 1 -> "≈ $whole tazas y 1/4"
      rem == 2 -> "≈ $whole tazas y media"
      else -> "≈ $whole tazas y 3/4"
    }
  }

  fun formatMonthYear(timestampMillis: Long): String {
    val raw = monthFormat.format(Date(timestampMillis))
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeEs) else it.toString() }
  }

  fun formatDate(timestampMillis: Long): String = dateFormat.format(Date(timestampMillis))
}
