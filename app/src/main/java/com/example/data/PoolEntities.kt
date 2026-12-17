package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.ExpenseCategory
import com.example.domain.PoolConfig
import com.example.domain.PoolExpense
import com.example.domain.PoolProduct
import com.example.domain.PoolShape
import com.example.domain.PoolSystem
import com.example.domain.ProductCategory
import com.example.domain.ProductUnit
import com.example.domain.SeasonMode

@Entity(tableName = "pool_config")
data class PoolConfigEntity(
  @PrimaryKey val id: Int = 1,
  val name: String,
  val shape: String,
  val system: String,
  val season: String,
  val lengthM: Double,
  val widthM: Double,
  val diameterM: Double,
  val depthMinM: Double,
  val depthMaxM: Double,
  val manualLiters: Double?,
) {
  fun toDomain(): PoolConfig =
    PoolConfig(
      id = id,
      name = name,
      shape = PoolShape.entries.firstOrNull { it.name == shape } ?: PoolShape.RECTANGULAR,
      system = PoolSystem.entries.firstOrNull { it.name == system } ?: PoolSystem.CHLORINE,
      season = SeasonMode.entries.firstOrNull { it.name == season } ?: SeasonMode.currentDefault(),
      lengthM = lengthM,
      widthM = widthM,
      diameterM = diameterM,
      depthMinM = depthMinM,
      depthMaxM = depthMaxM,
      manualLiters = manualLiters,
    )

  companion object {
    fun fromDomain(config: PoolConfig): PoolConfigEntity =
      PoolConfigEntity(
        id = config.id,
        name = config.name,
        shape = config.shape.name,
        system = config.system.name,
        season = config.season.name,
        lengthM = config.lengthM,
        widthM = config.widthM,
        diameterM = config.diameterM,
        depthMinM = config.depthMinM,
        depthMaxM = config.depthMaxM,
        manualLiters = config.manualLiters,
      )
  }
}

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey val id: String,
  val name: String,
  val subtitle: String,
  val category: String,
  val unit: String,
  val dosePer1000L: Double,
  val winterDoseMultiplier: Double,
  val summerFrequency: String,
  val winterFrequency: String,
  val stockAmount: Double,
  val supportsChlorine: Boolean,
  val supportsSalt: Boolean,
  val usageTip: String,
) {
  fun toDomain(): PoolProduct =
    PoolProduct(
      id = id,
      name = name,
      subtitle = subtitle,
      category = ProductCategory.entries.firstOrNull { it.name == category } ?: ProductCategory.SPECIALTY,
      unit = ProductUnit.entries.firstOrNull { it.name == unit } ?: ProductUnit.GRAMS,
      dosePer1000L = dosePer1000L,
      winterDoseMultiplier = winterDoseMultiplier,
      summerFrequency = summerFrequency,
      winterFrequency = winterFrequency,
      stockAmount = stockAmount,
      supportsChlorine = supportsChlorine,
      supportsSalt = supportsSalt,
      usageTip = usageTip,
    )

  companion object {
    fun fromDomain(product: PoolProduct): ProductEntity =
      ProductEntity(
        id = product.id,
        name = product.name,
        subtitle = product.subtitle,
        category = product.category.name,
        unit = product.unit.name,
        dosePer1000L = product.dosePer1000L,
        winterDoseMultiplier = product.winterDoseMultiplier,
        summerFrequency = product.summerFrequency,
        winterFrequency = product.winterFrequency,
        stockAmount = product.stockAmount,
        supportsChlorine = product.supportsChlorine,
        supportsSalt = product.supportsSalt,
        usageTip = product.usageTip,
      )
  }
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val description: String,
  val amount: Double,
  val category: String,
  val season: String,
  val timestampMillis: Long,
) {
  fun toDomain(): PoolExpense =
    PoolExpense(
      id = id,
      description = description,
      amount = amount,
      category = ExpenseCategory.entries.firstOrNull { it.name == category } ?: ExpenseCategory.OTHER,
      season = SeasonMode.entries.firstOrNull { it.name == season } ?: SeasonMode.SUMMER,
      timestampMillis = timestampMillis,
    )

  companion object {
    fun fromDomain(expense: PoolExpense): ExpenseEntity =
      ExpenseEntity(
        id = expense.id,
        description = expense.description,
        amount = expense.amount,
        category = expense.category.name,
        season = expense.season.name,
        timestampMillis = expense.timestampMillis,
      )
  }
}
