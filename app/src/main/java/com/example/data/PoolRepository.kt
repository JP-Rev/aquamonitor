package com.example.data

import com.example.domain.ExpenseCategory
import com.example.domain.MeasureFormatter
import com.example.domain.PoolCatalogData
import com.example.domain.PoolConfig
import com.example.domain.PoolExpense
import com.example.domain.PoolProduct
import com.example.domain.SeasonMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Contrato de datos desacoplado de la implementación local (Room).
 * Listo para conectar con Supabase en el futuro sin modificar pantallas ni ViewModels.
 */
interface PoolRepository {
  fun observePoolConfig(): Flow<PoolConfig>
  fun observeProducts(): Flow<List<PoolProduct>>
  fun observeExpenses(): Flow<List<PoolExpense>>

  suspend fun ensureSeeded()
  suspend fun savePoolConfig(config: PoolConfig)
  suspend fun setSeason(season: SeasonMode)
  suspend fun applyDose(productId: String, doseAmount: Double): Result<Double>
  suspend fun restockProduct(
    productId: String,
    addedAmount: Double,
    purchaseCost: Double?,
    season: SeasonMode,
  ): Result<Unit>
  suspend fun addExpense(expense: PoolExpense)
  suspend fun deleteExpense(expenseId: Long)
}

class RoomPoolRepository(private val dao: PoolDao) : PoolRepository {

  override fun observePoolConfig(): Flow<PoolConfig> =
    dao.observePoolConfig().map { it?.toDomain() ?: PoolConfig() }

  override fun observeProducts(): Flow<List<PoolProduct>> =
    dao.observeProducts().map { entities -> entities.map { it.toDomain() } }

  override fun observeExpenses(): Flow<List<PoolExpense>> =
    dao.observeExpenses().map { entities -> entities.map { it.toDomain() } }

  override suspend fun ensureSeeded() {
    if (dao.getPoolConfigOnce() == null) {
      dao.upsertPoolConfig(PoolConfigEntity.fromDomain(PoolConfig()))
    }
    if (dao.countProducts() == 0) {
      dao.upsertProducts(PoolCatalogData.defaultProducts.map { ProductEntity.fromDomain(it) })
    }
  }

  override suspend fun savePoolConfig(config: PoolConfig) {
    dao.upsertPoolConfig(PoolConfigEntity.fromDomain(config))
  }

  override suspend fun setSeason(season: SeasonMode) {
    val current = dao.getPoolConfigOnce()?.toDomain() ?: PoolConfig()
    dao.upsertPoolConfig(PoolConfigEntity.fromDomain(current.copy(season = season)))
  }

  override suspend fun applyDose(productId: String, doseAmount: Double): Result<Double> {
    val product = dao.getProductById(productId)?.toDomain()
      ?: return Result.failure(IllegalArgumentException("Producto no encontrado"))
    if (doseAmount <= 0.0) {
      return Result.failure(IllegalArgumentException("La dosis debe ser mayor a cero"))
    }
    val remaining = (product.stockAmount - doseAmount).coerceAtLeast(0.0)
    dao.updateProductStock(productId, remaining)
    return Result.success(remaining)
  }

  override suspend fun restockProduct(
    productId: String,
    addedAmount: Double,
    purchaseCost: Double?,
    season: SeasonMode,
  ): Result<Unit> {
    val product = dao.getProductById(productId)?.toDomain()
      ?: return Result.failure(IllegalArgumentException("Producto no encontrado"))
    if (addedAmount <= 0.0) {
      return Result.failure(IllegalArgumentException("Ingresá una cantidad mayor a cero"))
    }
    val updatedStock = product.stockAmount + addedAmount
    dao.updateProductStock(productId, updatedStock)

    if (purchaseCost != null && purchaseCost > 0.0) {
      val qtyFormatted = MeasureFormatter.formatQuantity(addedAmount, product.unit)
      dao.insertExpense(
        ExpenseEntity.fromDomain(
          PoolExpense(
            description = "Reposición ${product.name} ($qtyFormatted)",
            amount = purchaseCost,
            category = ExpenseCategory.CHEMICALS,
            season = season,
            timestampMillis = System.currentTimeMillis(),
          )
        )
      )
    }
    return Result.success(Unit)
  }

  override suspend fun addExpense(expense: PoolExpense) {
    dao.insertExpense(ExpenseEntity.fromDomain(expense))
  }

  override suspend fun deleteExpense(expenseId: Long) {
    dao.deleteExpenseById(expenseId)
  }
}
