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
  @Query("DELETE FROM pool_config")
  suspend fun clearPoolConfig()

  @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Query("SELECT COUNT(*) FROM products")
  suspend fun countProducts(): Int

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: String): ProductEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProducts(products: List<ProductEntity>)
  @Query("DELETE FROM products")
  suspend fun clearProducts()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProduct(product: ProductEntity)

  @Query("UPDATE products SET stockAmount = :newStock WHERE id = :productId")
  suspend fun updateProductStock(productId: String, newStock: Double)

  @Query("SELECT * FROM expenses ORDER BY timestampMillis DESC")
  fun observeExpenses(): Flow<List<ExpenseEntity>>
  @Query("SELECT * FROM expenses ORDER BY timestampMillis DESC")
  suspend fun getExpensesOnce(): List<ExpenseEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExpense(expense: ExpenseEntity): Long
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExpenses(expenses: List<ExpenseEntity>)
  @Query("DELETE FROM expenses")
  suspend fun clearExpenses()

  @Query("DELETE FROM expenses WHERE id = :expenseId")
  suspend fun deleteExpenseById(expenseId: Long)
}
