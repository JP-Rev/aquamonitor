package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PoolRepository
import com.example.domain.ExpenseCategory
import com.example.domain.MeasureFormatter
import com.example.domain.PoolCatalogData
import com.example.domain.PoolConfig
import com.example.domain.PoolExpense
import com.example.domain.PoolProduct
import com.example.domain.RoutineStep
import com.example.domain.SeasonMode
import com.example.domain.WaterDiagnosisSituation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PoolUiState(
  val isLoading: Boolean = true,
  val poolConfig: PoolConfig = PoolConfig(),
  val allProducts: List<PoolProduct> = emptyList(),
  val relevantProducts: List<PoolProduct> = emptyList(),
  val lowStockProducts: List<PoolProduct> = emptyList(),
  val expenses: List<PoolExpense> = emptyList(),
  val expenseSeasonFilter: SeasonMode? = null,
  val routineAdvice: String = "",
  val routineSteps: List<RoutineStep> = emptyList(),
  val diagnosisSituations: List<WaterDiagnosisSituation> = emptyList(),
) {
  val activeSeasonExpensesTotal: Double
    get() = expenses.filter { it.season == poolConfig.season }.sumOf { it.amount }

  val filteredExpenses: List<PoolExpense>
    get() =
      if (expenseSeasonFilter == null) expenses
      else expenses.filter { it.season == expenseSeasonFilter }

  val filteredExpensesTotal: Double
    get() = filteredExpenses.sumOf { it.amount }

  val expensesByCategory: List<Pair<ExpenseCategory, Double>>
    get() =
      ExpenseCategory.entries
        .map { category ->
          category to filteredExpenses.filter { it.category == category }.sumOf { it.amount }
        }
        .filter { it.second > 0.0 }
        .sortedByDescending { it.second }

  val expensesByMonth: List<Pair<String, Double>>
    get() =
      filteredExpenses
        .groupBy { MeasureFormatter.formatMonthYear(it.timestampMillis) }
        .map { (month, list) -> month to list.sumOf { it.amount } }
}

sealed interface PoolUiEvent {
  data class ShowMessage(val message: String) : PoolUiEvent
  data class ShowDeletedExpense(val expense: PoolExpense) : PoolUiEvent
}

class PoolViewModel(private val repository: PoolRepository) : ViewModel() {

  private val expenseFilter = MutableStateFlow<SeasonMode?>(null)
  private val _events = MutableSharedFlow<PoolUiEvent>()
  val events: SharedFlow<PoolUiEvent> = _events.asSharedFlow()

  val uiState: StateFlow<PoolUiState> =
    combine(
        repository.observePoolConfig(),
        repository.observeProducts(),
        repository.observeExpenses(),
        expenseFilter,
      ) { config, products, expenses, filter ->
        val relevant = products.filter { it.isRelevantFor(config.system) }
        val lowStock = relevant.filter { !it.hasEnoughStock(config.liters, config.season) }
        val (advice, steps) = PoolCatalogData.seasonalRoutine(config.season, config.system)
        val diagnosis = PoolCatalogData.diagnosisFor(config.system)

        PoolUiState(
          isLoading = false,
          poolConfig = config,
          allProducts = products,
          relevantProducts = relevant,
          lowStockProducts = lowStock,
          expenses = expenses,
          expenseSeasonFilter = filter,
          routineAdvice = advice,
          routineSteps = steps,
          diagnosisSituations = diagnosis,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PoolUiState(),
      )

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  fun setSeason(season: SeasonMode) {
    viewModelScope.launch {
      repository.setSeason(season)
      _events.emit(PoolUiEvent.ShowMessage("Temporada cambiada a ${season.label}"))
    }
  }

  fun savePoolConfig(config: PoolConfig) {
    viewModelScope.launch {
      repository.savePoolConfig(config)
      val litersFormatted = MeasureFormatter.formatLiters(config.liters)
      _events.emit(PoolUiEvent.ShowMessage("Piscina guardada: $litersFormatted"))
    }
  }

  fun applyDose(product: PoolProduct, multiplier: Double = 1.0) {
    val state = uiState.value
    val baseDose = product.calculateDose(state.poolConfig.liters, state.poolConfig.season)
    val dose = baseDose * multiplier
    if (dose <= 0.0) return

    if (product.stockAmount <= 0.0) {
      viewModelScope.launch {
        _events.emit(PoolUiEvent.ShowMessage("Sin stock de ${product.name}. Reponé para aplicar."))
      }
      return
    }

    viewModelScope.launch {
      repository.applyDose(product.id, dose).onSuccess { remaining ->
        val doseStr = MeasureFormatter.formatDoseExact(dose, product.unit)
        val cupStr = MeasureFormatter.formatHouseholdMeasure(dose)
        val remStr = MeasureFormatter.formatQuantity(remaining, product.unit)
        _events.emit(
          PoolUiEvent.ShowMessage(
            "Aplicado: $doseStr ($cupStr) de ${product.name}. Stock: $remStr"
          )
        )
      }
    }
  }

  fun restockProduct(
    product: PoolProduct,
    addedBaseAmount: Double,
    purchaseCost: Double?,
  ) {
    val season = uiState.value.poolConfig.season
    viewModelScope.launch {
      repository.restockProduct(product.id, addedBaseAmount, purchaseCost, season).onSuccess {
        val qty = MeasureFormatter.formatQuantity(addedBaseAmount, product.unit)
        val msg =
          if (purchaseCost != null && purchaseCost > 0.0) {
            "Stock sumado (+$qty) y gasto de ${MeasureFormatter.formatCurrency(purchaseCost)} registrado"
          } else {
            "Stock de ${product.name} actualizado (+$qty)"
          }
        _events.emit(PoolUiEvent.ShowMessage(msg))
      }
    }
  }

  fun setExpenseSeasonFilter(season: SeasonMode?) {
    expenseFilter.value = season
  }

  fun addExpense(
    description: String,
    amount: Double,
    category: ExpenseCategory,
    season: SeasonMode,
  ) {
    if (description.isBlank() || amount <= 0.0) return
    viewModelScope.launch {
      repository.addExpense(
        PoolExpense(
          description = description.trim(),
          amount = amount,
          category = category,
          season = season,
        )
      )
      _events.emit(
        PoolUiEvent.ShowMessage("Gasto registrado: ${MeasureFormatter.formatCurrency(amount)}")
      )
    }
  }

  fun deleteExpense(expense: PoolExpense) {
    viewModelScope.launch {
      repository.deleteExpense(expense.id)
      _events.emit(PoolUiEvent.ShowDeletedExpense(expense))
    }
  }

  fun restoreExpense(expense: PoolExpense) {
    viewModelScope.launch { repository.addExpense(expense.copy(id = 0L)) }
  }

  companion object {
    fun factory(repository: PoolRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return PoolViewModel(repository) as T
        }
      }
  }
}
