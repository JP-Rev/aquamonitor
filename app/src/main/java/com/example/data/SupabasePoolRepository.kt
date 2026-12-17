package com.example.data

import com.example.BuildConfig
import com.example.domain.ExpenseCategory
import com.example.domain.PoolCatalogData
import com.example.domain.PoolConfig
import com.example.domain.PoolExpense
import com.example.domain.PoolProduct
import com.example.domain.SeasonMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class SupabasePoolRepository(private val dao: PoolDao) : PoolRepository {
  private val local = RoomPoolRepository(dao)
  private val client = OkHttpClient()
  private val jsonMediaType = "application/json".toMediaType()

  private val projectUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/').removeSuffix("/rest/v1")
  private val apiKey = BuildConfig.SUPABASE_KEY.trim()
  private val enabled = projectUrl.isNotBlank() && apiKey.isNotBlank()
  private val restUrl = "$projectUrl/rest/v1"

  override fun observePoolConfig(): Flow<PoolConfig> = local.observePoolConfig()
  override fun observeProducts(): Flow<List<PoolProduct>> = local.observeProducts()
  override fun observeExpenses(): Flow<List<PoolExpense>> = local.observeExpenses()

  override suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    local.ensureSeeded()
    if (!enabled) return@withContext

    try {
      val remoteConfig = getArray("pool_config?select=*&id=eq.1").optJSONObject(0)
      val remoteProducts = getArray("products?select=*")
      val remoteExpenses = getArray("expenses?select=*")

      if (remoteConfig == null) {
        post("pool_config", JSONObject().apply {
          put("id", 1)
          put("name", "Mi piscina")
          put("shape", "RECTANGULAR")
          put("system", "CHLORINE")
          put("season", SeasonMode.currentDefault().name)
          put("lengthm", 8.0)
          put("widthm", 4.0)
          put("diameterm", 0.0)
          put("depthminm", 1.2)
          put("depthmaxm", 1.6)
          put("manualliters", JSONObject.NULL)
        }, preferMerge = true)
      }
      if (remoteProducts.length() == 0) {
        val products = JSONArray()
        PoolCatalogData.defaultProducts.forEach { products.put(productJson(it)) }
        post("products", products)
      }

      val configArray = getArray("pool_config?select=*&id=eq.1")
      val configEntity = if (configArray.length() > 0)
        configEntity(configArray.getJSONObject(0)) else PoolConfigEntity.fromDomain(PoolConfig())
      dao.clearPoolConfig()
      dao.upsertPoolConfig(configEntity)

      val productArray = getArray("products?select=*")
      dao.clearProducts()
      if (productArray.length() > 0) {
        val products = mutableListOf<ProductEntity>()
        for (i in 0 until productArray.length()) {
          products += productEntity(productArray.getJSONObject(i))
        }
        dao.upsertProducts(products)
      }

      val expenseArray = getArray("expenses?select=*")
      dao.clearExpenses()
      if (expenseArray.length() > 0) {
        val expenses = mutableListOf<ExpenseEntity>()
        for (i in 0 until expenseArray.length()) {
          expenses += expenseEntity(expenseArray.getJSONObject(i))
        }
        dao.insertExpenses(expenses)
      }
    } catch (_: Exception) {
      // Room remains available as an offline cache.
    }
  }

  override suspend fun savePoolConfig(config: PoolConfig) {
    local.savePoolConfig(config)
    if (!enabled) return
    withContext(Dispatchers.IO) {
      try {
        post("pool_config", poolConfigJson(config), preferMerge = true)
      } catch (_: Exception) {
      }
    }
  }

  override suspend fun setSeason(season: SeasonMode) {
    local.setSeason(season)
    if (!enabled) return
    withContext(Dispatchers.IO) {
      try {
        patch("pool_config?id=eq.1", JSONObject().put("season", season.name))
      } catch (_: Exception) {
      }
    }
  }

  override suspend fun applyDose(productId: String, doseAmount: Double): Result<Double> {
    val result = local.applyDose(productId, doseAmount)
    if (enabled && result.isSuccess) {
      withContext(Dispatchers.IO) {
        try {
          val remaining = result.getOrThrow()
          patch("products?id=eq.${encode(productId)}", JSONObject().put("stockamount", remaining))
        } catch (_: Exception) {
        }
      }
    }
    return result
  }

  override suspend fun restockProduct(
    productId: String,
    addedAmount: Double,
    purchaseCost: Double?,
    season: SeasonMode,
  ): Result<Unit> {
    val result = local.restockProduct(productId, addedAmount, purchaseCost, season)
    if (enabled && result.isSuccess) {
      withContext(Dispatchers.IO) {
        try {
          val product = dao.getProductById(productId)
          if (product != null) {
            patch(
              "products?id=eq.${encode(productId)}",
              JSONObject().put("stockamount", product.stockAmount),
            )
          }
          if (purchaseCost != null && purchaseCost > 0.0) {
            val newest = dao.getExpensesOnce().firstOrNull()
            if (newest != null) post("expenses", expenseJson(newest.toDomain()))
          }
        } catch (_: Exception) {
        }
      }
    }
    return result
  }

  override suspend fun addExpense(expense: PoolExpense) {
    local.addExpense(expense)
    if (!enabled) return
    withContext(Dispatchers.IO) {
      try {
        post("expenses", expenseJson(expense))
      } catch (_: Exception) {
      }
    }
  }

  override suspend fun deleteExpense(expenseId: Long) {
    local.deleteExpense(expenseId)
    if (!enabled) return
    withContext(Dispatchers.IO) {
      try {
        delete("expenses?id=eq.$expenseId")
      } catch (_: Exception) {
      }
    }
  }

  private fun getArray(path: String): JSONArray {
    val response = client.newCall(
      Request.Builder()
        .url("$restUrl/$path")
        .headers(supabaseHeaders())
        .get()
        .build()
    ).execute()
    response.use {
      if (!it.isSuccessful) throw IllegalStateException("Supabase GET failed: ${it.code}")
      return JSONArray(it.body?.string().orEmpty())
    }
  }

  private fun post(path: String, body: JSONObject, preferMerge: Boolean = false): String =
    request("POST", path, body.toString(), preferMerge)

  private fun post(path: String, body: JSONArray): String =
    request("POST", path, body.toString(), false)

  private fun patch(path: String, body: JSONObject): String =
    request("PATCH", path, body.toString(), false)

  private fun delete(path: String): String =
    request("DELETE", path, null, false)

  private fun request(method: String, path: String, body: String?, preferMerge: Boolean): String {
    val prefer = if (preferMerge) "return=representation,resolution=merge-duplicates"
    else "return=representation"
    val requestBuilder = Request.Builder()
      .url("$restUrl/$path")
      .headers(supabaseHeaders())
      .header("Prefer", prefer)
    val request = when (method) {
      "POST", "PATCH" -> requestBuilder.method(method, body.orEmpty().toRequestBody(jsonMediaType)).build()
      "DELETE" -> requestBuilder.delete().build()
      else -> requestBuilder.get().build()
    }
    client.newCall(request).execute().use { response ->
      val text = response.body?.string().orEmpty()
      if (!response.isSuccessful) throw IllegalStateException("Supabase $method failed: ${response.code}")
      return text
    }
  }

  private fun supabaseHeaders() = okhttp3.Headers.Builder()
    .add("apikey", apiKey)
    .add("Authorization", "Bearer $apiKey")
    .add("Content-Type", "application/json")
    .build()

  private fun encode(value: String) =
    java.net.URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")

  private fun poolConfigJson(config: PoolConfig) = JSONObject().apply {
    put("id", config.id)
    put("name", config.name)
    put("shape", config.shape.name)
    put("system", config.system.name)
    put("season", config.season.name)
    put("lengthm", config.lengthM)
    put("widthm", config.widthM)
    put("diameterm", config.diameterM)
    put("depthminm", config.depthMinM)
    put("depthmaxm", config.depthMaxM)
    if (config.manualLiters == null) put("manualliters", JSONObject.NULL)
    else put("manualliters", config.manualLiters)
  }

  private fun productJson(product: PoolProduct) = JSONObject().apply {
    put("id", product.id)
    put("name", product.name)
    put("subtitle", product.subtitle)
    put("category", product.category.name)
    put("unit", product.unit.name)
    put("doseper1000l", product.dosePer1000L)
    put("winterdosemultiplier", product.winterDoseMultiplier)
    put("summerfrequency", product.summerFrequency)
    put("winterfrequency", product.winterFrequency)
    put("stockamount", product.stockAmount)
    put("supportschlorine", product.supportsChlorine)
    put("supportssalt", product.supportsSalt)
    put("usagetip", product.usageTip)
  }

  private fun expenseJson(expense: PoolExpense) = JSONObject().apply {
    put("description", expense.description)
    put("amount", expense.amount)
    put("category", expense.category.name)
    put("season", expense.season.name)
    put("timestampmillis", expense.timestampMillis)
  }

  private fun configEntity(json: JSONObject) = PoolConfigEntity(
    id = json.optInt("id", 1),
    name = json.optString("name", "Mi piscina"),
    shape = json.optString("shape", "RECTANGULAR"),
    system = json.optString("system", "CHLORINE"),
    season = json.optString("season", SeasonMode.currentDefault().name),
    lengthM = json.optDouble("lengthm", 8.0),
    widthM = json.optDouble("widthm", 4.0),
    diameterM = json.optDouble("diameterm", 0.0),
    depthMinM = json.optDouble("depthminm", 1.2),
    depthMaxM = json.optDouble("depthmaxm", 1.6),
    manualLiters = if (json.isNull("manualliters")) null else json.optDouble("manualliters"),
  )

  private fun productEntity(json: JSONObject) = ProductEntity(
    id = json.getString("id"),
    name = json.optString("name"),
    subtitle = json.optString("subtitle"),
    category = json.optString("category", "SPECIALTY"),
    unit = json.optString("unit", "GRAMS"),
    dosePer1000L = json.optDouble("doseper1000l"),
    winterDoseMultiplier = json.optDouble("winterdosemultiplier", 1.0),
    summerFrequency = json.optString("summerfrequency"),
    winterFrequency = json.optString("winterfrequency"),
    stockAmount = json.optDouble("stockamount"),
    supportsChlorine = json.optBoolean("supportschlorine"),
    supportsSalt = json.optBoolean("supportssalt"),
    usageTip = json.optString("usagetip"),
  )

  private fun expenseEntity(json: JSONObject) = ExpenseEntity(
    id = json.optLong("id"),
    description = json.optString("description"),
    amount = json.optDouble("amount"),
    category = json.optString("category", ExpenseCategory.OTHER.name),
    season = json.optString("season", SeasonMode.SUMMER.name),
    timestampMillis = json.optLong("timestampmillis"),
  )
}
