package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.example.domain.MeasureFormatter
import com.example.domain.PoolProduct
import com.example.domain.ProductUnit

@Composable
fun RestockDialog(
  product: PoolProduct,
  onConfirm: (addedBaseAmount: Double, purchaseCost: Double?) -> Unit,
  onDismiss: () -> Unit,
) {
  var useLargeUnit by remember(product.id) { mutableStateOf(true) }
  var amountText by remember(product.id) { mutableStateOf("1") }
  var costText by remember(product.id) { mutableStateOf("") }

  val unitLabel = if (useLargeUnit) product.unit.largeLabel else product.unit.shortLabel
  val parsedAmount = amountText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
  val baseAmount =
    if (useLargeUnit) parsedAmount * product.unit.conversionFactor else parsedAmount
  val parsedCost = costText.trim().replace(',', '.').toDoubleOrNull()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Reponer ${product.name}",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text =
            "Stock actual: ${MeasureFormatter.formatQuantity(product.stockAmount, product.unit)}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = useLargeUnit,
            onClick = { useLargeUnit = true },
            label = {
              Text(if (product.unit == ProductUnit.GRAMS) "Kilos (kg)" else "Litros (L)")
            },
          )
          FilterChip(
            selected = !useLargeUnit,
            onClick = { useLargeUnit = false },
            label = {
              Text(if (product.unit == ProductUnit.GRAMS) "Gramos (g)" else "Mililitros (ml)")
            },
          )
        }

        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Cantidad comprada ($unitLabel)") },
          suffix = { Text(unitLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("restock_amount_input"),
        )

        OutlinedTextField(
          value = costText,
          onValueChange = { costText = it },
          label = { Text("Monto pagado (opcional)") },
          prefix = { Text("$ ") },
          supportingText = {
            Text("Si cargás el monto, se suma automáticamente a los gastos de la temporada.")
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("restock_cost_input"),
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(baseAmount, parsedCost) },
        enabled = baseAmount > 0.0,
        modifier = Modifier.testTag("confirm_restock_button"),
      ) {
        Text("Guardar reposición")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}
