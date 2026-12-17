package com.example.domain

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt

enum class PoolShape(val label: String, val formulaHint: String) {
  RECTANGULAR("Rectangular", "Largo × Ancho × Prof. promedio"),
  CIRCULAR("Circular", "π × radio² × Prof. promedio"),
  OVAL("Ovalada", "Largo × Ancho × Prof. promedio × 0,89"),
  KIDNEY("Riñón / Irregular", "Largo × Ancho máx. × Prof. promedio × 0,85"),
}

enum class PoolSystem(val label: String, val subtitle: String) {
  CHLORINE("Cloro tradicional", "Pastillas, granulado o líquido"),
  SALT("Clorador salino", "Electrólisis de sal"),
}

enum class SeasonMode(val label: String) {
  SUMMER("Verano"),
  WINTER("Invierno");

  companion object {
    fun currentDefault(): SeasonMode {
      val month = Calendar.getInstance().get(Calendar.MONTH)
      // Southern Hemisphere summer: Dec, Jan, Feb, Mar
      return if (month in listOf(Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY, Calendar.MARCH)) {
        SUMMER
      } else {
        WINTER
      }
    }
  }
}

enum class ProductUnit(
  val shortLabel: String,
  val largeLabel: String,
  val conversionFactor: Double = 1000.0,
) {
  GRAMS("g", "kg"),
  MILLILITERS("ml", "L"),
}

enum class ProductCategory(val label: String) {
  SANITIZER("Desinfección"),
  PH_BALANCE("Control de pH"),
  ALGAE("Antialgas"),
  CLARIFIER("Clarificador"),
  SPECIALTY("Especiales"),
}

enum class ExpenseCategory(val label: String) {
  CHEMICALS("Químicos"),
  ACCESSORIES("Accesorios"),
  MAINTENANCE("Limpieza y service"),
  WATER_ENERGY("Agua y energía"),
  OTHER("Otros"),
}

data class PoolConfig(
  val id: Int = 1,
  val name: String = "Mi Piscina",
  val shape: PoolShape = PoolShape.RECTANGULAR,
  val system: PoolSystem = PoolSystem.CHLORINE,
  val season: SeasonMode = SeasonMode.currentDefault(),
  val lengthM: Double = 8.0,
  val widthM: Double = 4.0,
  val diameterM: Double = 4.5,
  val depthMinM: Double = 1.2,
  val depthMaxM: Double = 1.8,
  val manualLiters: Double? = null,
) {
  val avgDepthM: Double
    get() = ((depthMinM + depthMaxM) / 2.0).coerceAtLeast(0.0)

  val liters: Int
    get() {
      val manual = manualLiters
      if (manual != null && manual > 0.0) {
        return manual.roundToInt()
      }
      val cubicMeters =
        when (shape) {
          PoolShape.RECTANGULAR -> lengthM * widthM * avgDepthM
          PoolShape.CIRCULAR -> PI * (diameterM / 2.0).pow(2) * avgDepthM
          PoolShape.OVAL -> lengthM * widthM * avgDepthM * 0.89
          PoolShape.KIDNEY -> lengthM * widthM * avgDepthM * 0.85
        }
      return (cubicMeters.coerceAtLeast(0.0) * 1000.0).roundToInt()
    }

  val cubicMeters: Double
    get() = liters / 1000.0
}

data class PoolProduct(
  val id: String,
  val name: String,
  val subtitle: String,
  val category: ProductCategory,
  val unit: ProductUnit,
  val dosePer1000L: Double,
  val winterDoseMultiplier: Double,
  val summerFrequency: String,
  val winterFrequency: String,
  val stockAmount: Double,
  val supportsChlorine: Boolean,
  val supportsSalt: Boolean,
  val usageTip: String,
) {
  fun isRelevantFor(system: PoolSystem): Boolean =
    when (system) {
      PoolSystem.CHLORINE -> supportsChlorine
      PoolSystem.SALT -> supportsSalt
    }

  fun calculateDose(liters: Int, season: SeasonMode): Double {
    if (liters <= 0) return 0.0
    val multiplier = if (season == SeasonMode.WINTER) winterDoseMultiplier else 1.0
    return (liters / 1000.0) * dosePer1000L * multiplier
  }

  fun frequencyFor(season: SeasonMode): String =
    if (season == SeasonMode.SUMMER) summerFrequency else winterFrequency

  fun hasEnoughStock(liters: Int, season: SeasonMode): Boolean =
    stockAmount >= calculateDose(liters, season)
}

data class PoolExpense(
  val id: Long = 0L,
  val description: String,
  val amount: Double,
  val category: ExpenseCategory,
  val season: SeasonMode,
  val timestampMillis: Long = System.currentTimeMillis(),
)

data class WaterDiagnosisSituation(
  val id: String,
  val symptomTitle: String,
  val shortTag: String,
  val probableCause: String,
  val recommendedProductId: String,
  val doseMultiplier: Double = 1.0,
  val practicalAdvice: String,
  val forChlorine: Boolean = true,
  val forSalt: Boolean = true,
)

data class RoutineStep(
  val id: String,
  val title: String,
  val cadence: String,
  val detail: String,
  val productId: String? = null,
)
