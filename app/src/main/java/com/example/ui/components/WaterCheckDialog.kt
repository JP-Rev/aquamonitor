package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.MeasureFormatter
import com.example.domain.PoolConfig
import com.example.domain.PoolProduct
import com.example.domain.WaterDiagnosisSituation
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CoralAlertContainer
import com.example.ui.theme.OnCoralAlertContainer

@Composable
fun WaterCheckDialog(
  situations: List<WaterDiagnosisSituation>,
  products: List<PoolProduct>,
  poolConfig: PoolConfig,
  onApplyRecommendedDose: (PoolProduct, Double) -> Unit,
  onDismiss: () -> Unit,
) {
  var expandedId by remember { mutableStateOf<String?>(null) }
  val productsById = remember(products) { products.associateBy { it.id } }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      color = MaterialTheme.colorScheme.background,
      tonalElevation = 6.dp,
      modifier =
        Modifier.fillMaxWidth(0.94f)
          .heightIn(max = 700.dp)
          .testTag("water_check_dialog"),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Surface(
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
              )
              Column {
                Text(
                  text = "¿Cómo está tu agua?",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                  text =
                    "${situations.size} situaciones · ${poolConfig.system.label} · ${
                      MeasureFormatter.formatLiters(poolConfig.liters)
                    }",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
              }
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_water_check_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Cerrar diagnóstico",
                tint = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
        ) {
          items(situations, key = { it.id }) { situation ->
            val isExpanded = expandedId == situation.id
            val product = productsById[situation.recommendedProductId]

            Card(
              onClick = { expandedId = if (isExpanded) null else situation.id },
              shape = MaterialTheme.shapes.large,
              colors =
                CardDefaults.cardColors(
                  containerColor =
                    if (isExpanded) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceContainerLow
                ),
              border =
                BorderStroke(
                  if (isExpanded) 1.5.dp else 1.dp,
                  if (isExpanded) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.fillMaxWidth().testTag("diagnosis_item_${situation.id}"),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                      Text(
                        text = situation.shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = situation.symptomTitle,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  Icon(
                    imageVector =
                      if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer" else "Expandir",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }

                AnimatedVisibility(
                  visible = isExpanded,
                  enter = expandVertically(),
                  exit = shrinkVertically(),
                ) {
                  Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(
                      text = "Causa probable: ${situation.probableCause}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (product != null && situation.doseMultiplier > 0.0) {
                      val dose =
                        product.calculateDose(poolConfig.liters, poolConfig.season) *
                          situation.doseMultiplier
                      val doseStr = MeasureFormatter.formatDoseExact(dose, product.unit)
                      val cupStr = MeasureFormatter.formatHouseholdMeasure(dose)
                      val enoughStock = product.stockAmount >= dose

                      Surface(
                        shape = MaterialTheme.shapes.medium,
                        color =
                          if (enoughStock) MaterialTheme.colorScheme.primaryContainer
                          else CoralAlertContainer,
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Column(
                          modifier = Modifier.padding(12.dp),
                          verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                          ) {
                            Icon(
                              imageVector = Icons.Default.Science,
                              contentDescription = null,
                              tint =
                                if (enoughStock) MaterialTheme.colorScheme.primary
                                else CoralAlert,
                              modifier = Modifier.size(18.dp),
                            )
                            Text(
                              text = "Usar: ${product.name}",
                              style = MaterialTheme.typography.titleSmall,
                              color =
                                if (enoughStock) MaterialTheme.colorScheme.onPrimaryContainer
                                else OnCoralAlertContainer,
                            )
                          }
                          Text(
                            text = "Dosis para ${MeasureFormatter.formatLiters(poolConfig.liters)}: $doseStr ($cupStr)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color =
                              if (enoughStock) MaterialTheme.colorScheme.onPrimaryContainer
                              else CoralAlert,
                          )
                          if (!enoughStock) {
                            Text(
                              text =
                                "Stock actual insuficiente (${
                                  MeasureFormatter.formatQuantity(product.stockAmount, product.unit)
                                })",
                              style = MaterialTheme.typography.bodySmall,
                              color = OnCoralAlertContainer,
                            )
                          }
                        }
                      }
                    }

                    Surface(
                      shape = MaterialTheme.shapes.medium,
                      color = MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                      ) {
                        Icon(
                          imageVector = Icons.Default.Lightbulb,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.tertiary,
                          modifier = Modifier.size(18.dp),
                        )
                        Text(
                          text = situation.practicalAdvice,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }

                    if (product != null && situation.doseMultiplier > 0.0) {
                      Button(
                        onClick = {
                          onApplyRecommendedDose(product, situation.doseMultiplier)
                        },
                        enabled = product.stockAmount > 0.0,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Default.CheckCircle,
                          contentDescription = null,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aplicar esta dosis y descontar stock")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
