package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MeasureFormatter
import com.example.domain.PoolProduct
import com.example.domain.RoutineStep
import com.example.domain.SeasonMode
import com.example.ui.PoolUiState
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralAlertContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.OnCoralAlertContainer
import com.example.ui.theme.SunlitAmber
import com.example.ui.theme.WarmSand
import com.example.ui.theme.WinterContainer
import com.example.ui.theme.WinterIndigo

@Composable
fun HomeScreen(
  uiState: PoolUiState,
  onSelectSeason: (SeasonMode) -> Unit,
  onNavigateToCalculator: () -> Unit,
  onNavigateToProducts: () -> Unit,
  onNavigateToExpenses: () -> Unit,
  onOpenWaterDiagnosis: () -> Unit,
  onApplyDose: (PoolProduct) -> Unit,
  modifier: Modifier = Modifier,
) {
  val config = uiState.poolConfig
  val productsById = uiState.allProducts.associateBy { it.id }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Pool Summary Card with generated water artwork
      item {
        PoolHeroCard(
          poolName = config.name,
          liters = config.liters,
          cubicMeters = config.cubicMeters,
          shapeLabel = config.shape.label,
          systemLabel = config.system.label,
          onEditMeasures = onNavigateToCalculator,
        )
      }

      // Season Selector: Verano / Invierno
      item {
        SeasonSelectorCard(
          selectedSeason = config.season,
          onSelectSeason = onSelectSeason,
        )
      }

      // Quick Metric Row: Gastos de la temporada + Stock status
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SeasonExpenseSummaryCard(
            season = config.season,
            total = uiState.activeSeasonExpensesTotal,
            count = uiState.expenses.count { it.season == config.season },
            onClick = onNavigateToExpenses,
            modifier = Modifier.weight(1f),
          )
          StockHealthSummaryCard(
            lowStockCount = uiState.lowStockProducts.size,
            totalTracked = uiState.relevantProducts.size,
            onClick = onNavigateToProducts,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Water Diagnosis Quick Launch Banner
      item {
        Surface(
          onClick = onOpenWaterDiagnosis,
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
          modifier = Modifier.fillMaxWidth().testTag("home_water_check_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.water_check_cta),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = "Elegí el síntoma y mirá qué producto usar con tazas exactas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Abrir diagnóstico",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // Seasonal Routine Header & Advice
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Rutina de ${config.season.label}",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Surface(
              shape = MaterialTheme.shapes.small,
              color =
                if (config.season == SeasonMode.SUMMER) WarmSand else WinterContainer,
            ) {
              Text(
                text = config.system.label,
                style = MaterialTheme.typography.labelMedium,
                color =
                  if (config.season == SeasonMode.SUMMER) SunlitAmber else WinterIndigo,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = uiState.routineAdvice,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }

      // Routine Steps with calculated doses + cup equivalents
      items(uiState.routineSteps, key = { it.id }) { step ->
        val linkedProduct = step.productId?.let { productsById[it] }
        RoutineStepCard(
          step = step,
          product = linkedProduct,
          poolLiters = config.liters,
          season = config.season,
          onApplyDose = { if (linkedProduct != null) onApplyDose(linkedProduct) },
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun PoolHeroCard(
  poolName: String,
  liters: Int,
  cubicMeters: Double,
  shapeLabel: String,
  systemLabel: String,
  onEditMeasures: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.extraLarge,
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
      Image(
        painter = painterResource(id = R.drawable.img_pool_hero),
        contentDescription = "Superficie cristalina de piscina",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0x88042A38),
                    Color(0xBB043040),
                    Color(0xEB032431),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Default.WaterDrop,
              contentDescription = null,
              tint = Color(0xFF8BE5F8),
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = poolName.ifBlank { "Mi Piscina" },
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
          }

          Surface(
            onClick = onEditMeasures,
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier.testTag("hero_edit_pool_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editar medidas",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Medidas",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Volumen calculado",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFBFEFF9),
          )
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = MeasureFormatter.formatLiters(liters),
              style = MaterialTheme.typography.displayMedium,
              color = Color.White,
            )
            Text(
              text = "(${MeasureFormatter.formatCubicMeters(cubicMeters)})",
              style = MaterialTheme.typography.titleMedium,
              color = Color(0xFFD9F5FC),
              modifier = Modifier.padding(bottom = 5.dp),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroBadge(text = shapeLabel)
            HeroBadge(text = systemLabel)
          }
        }
      }
    }
  }
}

@Composable
private fun HeroBadge(text: String) {
  Surface(
    shape = RoundedCornerShape(50),
    color = Color.White.copy(alpha = 0.16f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun SeasonSelectorCard(
  selectedSeason: SeasonMode,
  onSelectSeason: (SeasonMode) -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Temporada activa",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SeasonTogglePill(
          label = stringResource(R.string.season_summer),
          subtitle = "Uso intenso",
          selected = selectedSeason == SeasonMode.SUMMER,
          icon = Icons.Default.WbSunny,
          selectedContainer = WarmSand,
          selectedContent = SunlitAmber,
          onClick = { onSelectSeason(SeasonMode.SUMMER) },
          modifier = Modifier.weight(1f).testTag("season_summer_button"),
        )
        SeasonTogglePill(
          label = stringResource(R.string.season_winter),
          subtitle = "Mantenimiento",
          selected = selectedSeason == SeasonMode.WINTER,
          icon = Icons.Default.AcUnit,
          selectedContainer = WinterContainer,
          selectedContent = WinterIndigo,
          onClick = { onSelectSeason(SeasonMode.WINTER) },
          modifier = Modifier.weight(1f).testTag("season_winter_button"),
        )
      }
    }
  }
}

@Composable
private fun SeasonTogglePill(
  label: String,
  subtitle: String,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selectedContainer: Color,
  selectedContent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = if (selected) selectedContainer else MaterialTheme.colorScheme.surfaceVariant,
    border =
      if (selected) BorderStroke(1.5.dp, selectedContent.copy(alpha = 0.7f))
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) selectedContent else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp),
      )
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          color = if (selected) selectedContent else MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color =
            if (selected) selectedContent.copy(alpha = 0.85f)
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun SeasonExpenseSummaryCard(
  season: SeasonMode,
  total: Double,
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.testTag("home_expenses_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Payments,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Gasto ${season.label}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = MeasureFormatter.formatCurrency(total),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = if (count == 1) "1 compra registrada" else "$count compras registradas",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun StockHealthSummaryCard(
  lowStockCount: Int,
  totalTracked: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasAlert = lowStockCount > 0
  Card(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (hasAlert) CoralAlertContainer else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        1.dp,
        if (hasAlert) CoralAlert.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = modifier.testTag("home_stock_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = if (hasAlert) Icons.Outlined.WarningAmber else Icons.Default.Inventory2,
          contentDescription = null,
          tint = if (hasAlert) CoralAlert else EmeraldOk,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Stock productos",
          style = MaterialTheme.typography.labelMedium,
          color = if (hasAlert) OnCoralAlertContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = if (hasAlert) "$lowStockCount para reponer" else "Stock completo",
        style = MaterialTheme.typography.headlineSmall,
        color = if (hasAlert) OnCoralAlertContainer else MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "$totalTracked productos activos",
        style = MaterialTheme.typography.bodySmall,
        color =
          if (hasAlert) OnCoralAlertContainer.copy(alpha = 0.8f)
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun RoutineStepCard(
  step: RoutineStep,
  product: PoolProduct?,
  poolLiters: Int,
  season: SeasonMode,
  onApplyDose: () -> Unit,
) {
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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = step.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = step.cadence,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = step.detail,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (product != null) {
        val dose = product.calculateDose(poolLiters, season)
        val exactText = MeasureFormatter.formatDoseExact(dose, product.unit)
        val cupText = MeasureFormatter.formatHouseholdMeasure(dose)
        val enoughStock = product.hasEnoughStock(poolLiters, season)

        Surface(
          shape = MaterialTheme.shapes.medium,
          color =
            if (enoughStock) MaterialTheme.colorScheme.surfaceVariant
            else CoralAlertContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Science,
                  contentDescription = null,
                  tint = if (enoughStock) MaterialTheme.colorScheme.primary else CoralAlert,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = product.name,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (enoughStock) MaterialTheme.colorScheme.onSurface else OnCoralAlertContainer,
                )
              }
              Text(
                text = "$exactText ($cupText)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (enoughStock) MaterialTheme.colorScheme.primary else CoralAlert,
              )
              Text(
                text =
                  if (enoughStock) {
                    "Stock disponible: ${MeasureFormatter.formatQuantity(product.stockAmount, product.unit)}"
                  } else {
                    "Stock bajo: ${MeasureFormatter.formatQuantity(product.stockAmount, product.unit)}"
                  },
                style = MaterialTheme.typography.bodySmall,
                color =
                  if (enoughStock) MaterialTheme.colorScheme.onSurfaceVariant
                  else OnCoralAlertContainer,
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            FilledTonalButton(
              onClick = onApplyDose,
              enabled = product.stockAmount > 0.0,
              colors =
                ButtonDefaults.filledTonalButtonColors(
                  containerColor =
                    if (enoughStock) EmeraldContainer else MaterialTheme.colorScheme.surface,
                  contentColor = if (enoughStock) EmeraldOk else CoralAlert,
                ),
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "Aplicar", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}
