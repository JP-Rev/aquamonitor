package com.example

import com.example.domain.MeasureFormatter
import com.example.domain.PoolCatalogData
import com.example.domain.PoolConfig
import com.example.domain.PoolShape
import com.example.domain.PoolSystem
import com.example.domain.SeasonMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolCalculationsTest {

  @Test
  fun defaultRectangularPoolCalculates48000Liters() {
    val pool = PoolConfig(
      shape = PoolShape.RECTANGULAR,
      lengthM = 8.0,
      widthM = 4.0,
      depthMinM = 1.2,
      depthMaxM = 1.8,
    )
    assertEquals(48000, pool.liters)
    assertEquals(48.0, pool.cubicMeters, 0.001)
  }

  @Test
  fun productDosesAndHouseholdCupEquivalentsMatch48000L() {
    val cloro = PoolCatalogData.defaultProducts.first { it.id == "cloro_granulado" }
    val doseCloro = cloro.calculateDose(48000, SeasonMode.SUMMER)
    assertEquals(720.0, doseCloro, 0.01)
    assertEquals("≈ 3 tazas", MeasureFormatter.formatHouseholdMeasure(doseCloro))

    val alguicida = PoolCatalogData.defaultProducts.first { it.id == "alguicida" }
    val doseAlguicida = alguicida.calculateDose(48000, SeasonMode.SUMMER)
    assertEquals(144.0, doseAlguicida, 0.01)
    assertEquals("≈ 1/2 taza", MeasureFormatter.formatHouseholdMeasure(doseAlguicida))
  }

  @Test
  fun winterReducesCloroDoseAndStockCheckDetectsShortage() {
    val cloro = PoolCatalogData.defaultProducts.first { it.id == "cloro_granulado" }
    val winterDose = cloro.calculateDose(48000, SeasonMode.WINTER)
    assertEquals(360.0, winterDose, 0.01)
    assertEquals("≈ 1 taza y media", MeasureFormatter.formatHouseholdMeasure(winterDose))

    val lowStockCloro = cloro.copy(stockAmount = 500.0)
    assertFalse(lowStockCloro.hasEnoughStock(48000, SeasonMode.SUMMER))
    assertTrue(lowStockCloro.hasEnoughStock(48000, SeasonMode.WINTER))
  }

  @Test
  fun waterDiagnosisAdaptsToChlorineVsSalt() {
    val chlorineSituations = PoolCatalogData.diagnosisFor(PoolSystem.CHLORINE)
    val saltSituations = PoolCatalogData.diagnosisFor(PoolSystem.SALT)

    assertTrue(chlorineSituations.any { it.id == "cloro_bajo" })
    assertFalse(chlorineSituations.any { it.id == "sal_baja" })

    assertTrue(saltSituations.any { it.id == "sal_baja" })
    assertFalse(saltSituations.any { it.id == "cloro_bajo" })
  }
}
