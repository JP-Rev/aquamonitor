package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [PoolConfigEntity::class, ProductEntity::class, ExpenseEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class PoolDatabase : RoomDatabase() {
  abstract fun poolDao(): PoolDao

  companion object {
    @Volatile private var instance: PoolDatabase? = null

    fun getInstance(context: Context): PoolDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                PoolDatabase::class.java,
                "mi_piscina.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
