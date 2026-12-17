package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.ExpenseCategory
import com.example.domain.SeasonMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddExpenseDialog(
  defaultSeason: SeasonMode,
  onConfirm: (description: String, amount: Double, category: ExpenseCategory, season: SeasonMode) -> Unit,
  onDismiss: () -> Unit,
) {
  var description by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(ExpenseCategory.CHEMICALS) }
  var selectedSeason by remember { mutableStateOf(defaultSeason) }

  val parsedAmount = amountText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Registrar gasto",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Descripción") },
          placeholder = { Text("Ej: Bidón cloro 10 L o barrefondo") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("expense_description_input"),
        )

        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Monto") },
          prefix = { Text("$ ") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Categoría",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ExpenseCategory.entries.forEach { category ->
              FilterChip(
                selected = selectedCategory == category,
                onClick = { selectedCategory = category },
                label = { Text(category.label) },
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Temporada",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeasonMode.entries.forEach { season ->
              FilterChip(
                selected = selectedSeason == season,
                onClick = { selectedSeason = season },
                label = { Text(season.label) },
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(description, parsedAmount, selectedCategory, selectedSeason) },
        enabled = description.isNotBlank() && parsedAmount > 0.0,
        modifier = Modifier.testTag("confirm_add_expense_button"),
      ) {
        Text("Guardar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}
