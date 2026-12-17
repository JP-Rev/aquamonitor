package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PoolDao {
  @Query("SELECT * FROM pool_config WHERE id = 1 LIMIT 1")
  fun observePoolConfig(): Flow<PoolConfigEntity?>

  @Query("SELECT * FROM pool_config WHERE id = 1 LIMIT 1")
  suspend fun getPoolConfigOnce(): PoolConfigEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPoolConfig(config: PoolConfigEntity)

  @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Query("SELECT COUNT(*) FROM products")
  suspend fun countProducts(): Int

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: String): ProductEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProducts(products: List<ProductEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProduct(product: ProductEntity)

  @Query("UPDATE products SET stockAmount = :newStock WHERE id = :productId")
  suspend fun updateProductStock(productId: String, newStock: Double)

  @Query("SELECT * FROM expenses ORDER BY timestampMillis DESC")
  fun observeExpenses(): Flow<List<ExpenseEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExpense(expense: ExpenseEntity): Long

  @Query("DELETE FROM expenses WHERE id = :expenseId")
  suspend fun deleteExpenseById(expenseId: Long)
}
