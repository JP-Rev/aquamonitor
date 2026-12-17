package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ExpenseCategory
import com.example.domain.MeasureFormatter
import com.example.domain.PoolExpense
import com.example.domain.SeasonMode
import com.example.ui.PoolUiState
import com.example.ui.components.AddExpenseDialog

@Composable
fun ExpensesScreen(
  uiState: PoolUiState,
  onSelectSeasonFilter: (SeasonMode?) -> Unit,
  onAddExpense: (String, Double, ExpenseCategory, SeasonMode) -> Unit,
  onDeleteExpense: (PoolExpense) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddDialog by remember { mutableStateOf(false) }

  val filteredExpenses = uiState.filteredExpenses
  val total = uiState.filteredExpensesTotal
  val filterLabel = uiState.expenseSeasonFilter?.label ?: "Todas las temporadas"

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Gastos de temporada",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Totales por categoría y mes por mes",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Season filter chips
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = uiState.expenseSeasonFilter == null,
            onClick = { onSelectSeasonFilter(null) },
            label = { Text("Todas") },
          )
          FilterChip(
            selected = uiState.expenseSeasonFilter == SeasonMode.SUMMER,
            onClick = { onSelectSeasonFilter(SeasonMode.SUMMER) },
            label = { Text(SeasonMode.SUMMER.label) },
          )
          FilterChip(
            selected = uiState.expenseSeasonFilter == SeasonMode.WINTER,
            onClick = { onSelectSeasonFilter(SeasonMode.WINTER) },
            label = { Text(SeasonMode.WINTER.label) },
          )
        }
      }

      // Total Spent Card
      item {
        Card(
          shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Total · $filterLabel",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
                Text(
                  text = MeasureFormatter.formatCurrency(total),
                  style = MaterialTheme.typography.displayMedium,
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("expenses_total_text"),
                )
                Text(
                  text =
                    if (filteredExpenses.size == 1) "1 movimiento registrado"
                    else "${filteredExpenses.size} movimientos registrados",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
              }

              Icon(
                imageVector = Icons.Default.Payments,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.35f),
                modifier = Modifier.size(44.dp),
              )
            }

            Button(
              onClick = { showAddDialog = true },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                  contentColor = MaterialTheme.colorScheme.primary,
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_expense_button"),
            ) {
              Icon(Icons.Default.Add, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.add_expense))
            }
          }
        }
      }

      if (filteredExpenses.isEmpty()) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = "Todavía no hay gastos en $filterLabel",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  "Podés cargar compras con el botón de arriba o al reponer stock desde Productos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        // Category breakdown
        if (uiState.expensesByCategory.isNotEmpty()) {
          item {
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = "Por categoría",
                  style = MaterialTheme.typography.titleMedium,
                )
                uiState.expensesByCategory.forEach { (category, amount) ->
                  val ratio = if (total > 0.0) (amount / total).toFloat().coerceIn(0f, 1f) else 0f
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = categoryIcon(category),
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = category.label,
                          style = MaterialTheme.typography.bodyMedium,
                        )
                      }
                      Text(
                        text =
                          "${MeasureFormatter.formatCurrency(amount)} (${(ratio * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    LinearProgressIndicator(
                      progress = { ratio },
                      modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    )
                  }
                }
              }
            }
          }
        }

        // Month-by-month breakdown
        if (uiState.expensesByMonth.isNotEmpty()) {
          item {
            Card(
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = "Mes por mes",
                    style = MaterialTheme.typography.titleMedium,
                  )
                }
                uiState.expensesByMonth.forEach { (month, amount) ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = month,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = MeasureFormatter.formatCurrency(amount),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }

        // Detailed expense history
        item {
          Text(
            text = "Movimientos",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        items(filteredExpenses, key = { it.id }) { expense ->
          ExpenseRowCard(
            expense = expense,
            onDelete = { onDeleteExpense(expense) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }

  if (showAddDialog) {
    AddExpenseDialog(
      defaultSeason = uiState.poolConfig.season,
      onConfirm = { description, amount, category, season ->
        onAddExpense(description, amount, category, season)
        showAddDialog = false
      },
      onDismiss = { showAddDialog = false },
    )
  }
}

@Composable
private fun ExpenseRowCard(
  expense: PoolExpense,
  onDelete: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("expense_item_${expense.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Icon(
            imageVector = categoryIcon(expense.category),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(10.dp).size(20.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = expense.description,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              "${expense.category.label} · ${expense.season.label} · ${
                MeasureFormatter.formatDate(expense.timestampMillis)
              }",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = MeasureFormatter.formatCurrency(expense.amount),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_expense_${expense.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Eliminar gasto",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

private fun categoryIcon(category: ExpenseCategory): ImageVector =
  when (category) {
    ExpenseCategory.CHEMICALS -> Icons.Default.Science
    ExpenseCategory.ACCESSORIES -> Icons.Default.Build
    ExpenseCategory.MAINTENANCE -> Icons.Default.CleaningServices
    ExpenseCategory.WATER_ENERGY -> Icons.Default.WaterDrop
    ExpenseCategory.OTHER -> Icons.Default.ReceiptLong
  }
