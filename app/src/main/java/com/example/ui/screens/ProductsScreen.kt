package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MeasureFormatter
import com.example.domain.PoolConfig
import com.example.domain.PoolProduct
import com.example.domain.ProductCategory
import com.example.domain.SeasonMode
import com.example.ui.components.RestockDialog
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralAlertContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.OnCoralAlertContainer

@Composable
fun ProductsScreen(
  products: List<PoolProduct>,
  poolConfig: PoolConfig,
  onOpenWaterDiagnosis: () -> Unit,
  onApplyDose: (PoolProduct) -> Unit,
  onRestockProduct: (PoolProduct, Double, Double?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
  var restockingProduct by remember { mutableStateOf<PoolProduct?>(null) }

  val filteredProducts =
    remember(products, selectedCategory) {
      if (selectedCategory == null) products
      else products.filter { it.category == selectedCategory }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Productos y stock",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              "Dosis exactas para ${MeasureFormatter.formatLiters(poolConfig.liters)} · Temporada ${poolConfig.season.label} (${poolConfig.system.label})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Prominent "¿Cómo está tu agua?" button above catalog
      item {
        Button(
          onClick = onOpenWaterDiagnosis,
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("water_check_button"),
        ) {
          Icon(
            imageVector = Icons.Default.HelpOutline,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.water_check_cta),
            style = MaterialTheme.typography.titleSmall,
          )
        }
      }

      // Category Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = selectedCategory == null,
              onClick = { selectedCategory = null },
              label = { Text("Todos (${products.size})") },
            )
          }
          items(ProductCategory.entries) { category ->
            val count = products.count { it.category == category }
            if (count > 0) {
              FilterChip(
                selected = selectedCategory == category,
                onClick = {
                  selectedCategory = if (selectedCategory == category) null else category
                },
                label = { Text(category.label) },
              )
            }
          }
        }
      }

      // Product Cards
      items(filteredProducts, key = { it.id }) { product ->
        ProductCatalogCard(
          product = product,
          poolLiters = poolConfig.liters,
          season = poolConfig.season,
          onApplyDose = { onApplyDose(product) },
          onRestockClick = { restockingProduct = product },
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }

  restockingProduct?.let { target ->
    RestockDialog(
      product = target,
      onConfirm = { addedBaseAmount, purchaseCost ->
        onRestockProduct(target, addedBaseAmount, purchaseCost)
        restockingProduct = null
      },
      onDismiss = { restockingProduct = null },
    )
  }
}

@Composable
private fun ProductCatalogCard(
  product: PoolProduct,
  poolLiters: Int,
  season: SeasonMode,
  onApplyDose: () -> Unit,
  onRestockClick: () -> Unit,
) {
  var showTip by remember(product.id) { mutableStateOf(false) }

  val dose = product.calculateDose(poolLiters, season)
  val doseExact = MeasureFormatter.formatDoseExact(dose, product.unit)
  val cupEquivalent = MeasureFormatter.formatHouseholdMeasure(dose)
  val enoughStock = product.hasEnoughStock(poolLiters, season)
  val stockText = MeasureFormatter.formatQuantity(product.stockAmount, product.unit)
  val dosesRemaining = if (dose > 0.0) (product.stockAmount / dose).toInt() else 0

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        if (enoughStock) 1.dp else 1.5.dp,
        if (enoughStock) MaterialTheme.colorScheme.outlineVariant else CoralAlert.copy(alpha = 0.7f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("product_card_${product.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Title & Category badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = product.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = product.category.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      // Dose + Household cup equivalent panel
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Dosis recomendada (${season.label})",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Text(
              text = doseExact,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = product.frequencyFor(season),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            )
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.LocalDrink,
                contentDescription = "Equivalente en tazas",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = cupEquivalent,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Stock Indicator & Alert
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Stock actual: $stockText",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (enoughStock) MaterialTheme.colorScheme.onSurface else CoralAlert,
          )
          Text(
            text =
              if (dosesRemaining > 0) "Alcanza para $dosesRemaining dosis"
              else "Sin dosis completa",
            style = MaterialTheme.typography.bodySmall,
            color = if (enoughStock) MaterialTheme.colorScheme.onSurfaceVariant else CoralAlert,
          )
        }

        val progress =
          if (dose > 0.0) (product.stockAmount / (dose * 6.0)).toFloat().coerceIn(0.05f, 1f)
          else 0.5f

        LinearProgressIndicator(
          progress = { if (product.stockAmount <= 0.0) 0f else progress },
          color = if (enoughStock) EmeraldOk else CoralAlert,
          trackColor =
            if (enoughStock) MaterialTheme.colorScheme.surfaceVariant else CoralAlertContainer,
          modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
        )

        if (!enoughStock) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = CoralAlertContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = CoralAlert,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.low_stock_warning),
                style = MaterialTheme.typography.labelMedium,
                color = OnCoralAlertContainer,
              )
            }
          }
        }
      }

      // Action Buttons (min 48dp height)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalButton(
          onClick = onApplyDose,
          enabled = product.stockAmount > 0.0,
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = EmeraldContainer,
              contentColor = EmeraldOk,
            ),
          modifier =
            Modifier.weight(1f).height(48.dp).testTag("apply_dose_button_${product.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.apply_dose))
        }

        OutlinedButton(
          onClick = onRestockClick,
          modifier =
            Modifier.weight(1f).height(48.dp).testTag("restock_button_${product.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = stringResource(R.string.restock_product))
        }
      }

      // Usage Tip Toggle
      TextButton(
        onClick = { showTip = !showTip },
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (showTip) "Ocultar modo de uso" else "Ver modo de uso",
          style = MaterialTheme.typography.labelMedium,
        )
      }

      AnimatedVisibility(visible = showTip) {
        Text(
          text = product.usageTip,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
