package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.MeasureFormatter
import com.example.domain.PoolConfig
import com.example.domain.PoolShape
import com.example.domain.PoolSystem
import java.util.Locale

@Composable
fun CalculatorScreen(
  poolConfig: PoolConfig,
  onSaveConfig: (PoolConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  var name by remember(poolConfig.id) { mutableStateOf(poolConfig.name) }
  var shape by remember(poolConfig.id) { mutableStateOf(poolConfig.shape) }
  var system by remember(poolConfig.id) { mutableStateOf(poolConfig.system) }
  var useManualLiters by remember(poolConfig.id) { mutableStateOf(poolConfig.manualLiters != null) }

  var lengthText by remember(poolConfig.id) { mutableStateOf(formatNumInput(poolConfig.lengthM)) }
  var widthText by remember(poolConfig.id) { mutableStateOf(formatNumInput(poolConfig.widthM)) }
  var diameterText by remember(poolConfig.id) { mutableStateOf(formatNumInput(poolConfig.diameterM)) }
  var depthMinText by remember(poolConfig.id) { mutableStateOf(formatNumInput(poolConfig.depthMinM)) }
  var depthMaxText by remember(poolConfig.id) { mutableStateOf(formatNumInput(poolConfig.depthMaxM)) }
  var manualLitersText by remember(poolConfig.id) {
    mutableStateOf(poolConfig.manualLiters?.toInt()?.toString() ?: poolConfig.liters.toString())
  }

  LaunchedEffect(poolConfig) {
    name = poolConfig.name
    shape = poolConfig.shape
    system = poolConfig.system
    useManualLiters = poolConfig.manualLiters != null
    lengthText = formatNumInput(poolConfig.lengthM)
    widthText = formatNumInput(poolConfig.widthM)
    diameterText = formatNumInput(poolConfig.diameterM)
    depthMinText = formatNumInput(poolConfig.depthMinM)
    depthMaxText = formatNumInput(poolConfig.depthMaxM)
    if (poolConfig.manualLiters != null) {
      manualLitersText = poolConfig.manualLiters.toInt().toString()
    }
  }

  val previewConfig =
    PoolConfig(
      id = poolConfig.id,
      name = name.ifBlank { "Mi Piscina" },
      shape = shape,
      system = system,
      season = poolConfig.season,
      lengthM = parseDecimal(lengthText, 0.0),
      widthM = parseDecimal(widthText, 0.0),
      diameterM = parseDecimal(diameterText, 0.0),
      depthMinM = parseDecimal(depthMinText, 0.0),
      depthMaxM = parseDecimal(depthMaxText, 0.0),
      manualLiters = if (useManualLiters) parseDecimal(manualLitersText, 0.0) else null,
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Calculadora de litros",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Ajustá la forma, medidas y sistema para calcular tus dosis exactas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Live Volume Result Preview + Shape Blueprint
      item {
        Card(
          shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = if (useManualLiters) "Volumen ingresado" else shape.formulaHint,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
              )
              Text(
                text = MeasureFormatter.formatLiters(previewConfig.liters),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("calculated_liters_text"),
              )
              Text(
                text = "${MeasureFormatter.formatCubicMeters(previewConfig.cubicMeters)} · ${system.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
              )
            }

            Spacer(modifier = Modifier.width(12.dp))
            PoolShapeBlueprint(
              shape = shape,
              strokeColor = MaterialTheme.colorScheme.onPrimary,
              fillColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
              modifier = Modifier.size(84.dp),
            )
          }
        }
      }

      // Pool Name & Treatment System
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            OutlinedTextField(
              value = name,
              onValueChange = { name = it },
              label = { Text("Nombre de la piscina") },
              singleLine = true,
              leadingIcon = { Icon(Icons.Default.Pool, contentDescription = null) },
              modifier = Modifier.fillMaxWidth().testTag("pool_name_input"),
            )

            Text(
              text = "Sistema de desinfección",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              PoolSystem.entries.forEach { option ->
                val isSelected = system == option
                Surface(
                  onClick = { system = option },
                  shape = MaterialTheme.shapes.medium,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                  border =
                    BorderStroke(
                      if (isSelected) 1.5.dp else 1.dp,
                      if (isSelected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                    ),
                  modifier = Modifier.weight(1f).testTag("system_${option.name.lowercase()}"),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = option.label,
                      style = MaterialTheme.typography.titleSmall,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = option.subtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Shape & Dimensions Card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                  imageVector = Icons.Default.Straighten,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "Forma y medidas",
                  style = MaterialTheme.typography.titleMedium,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Litros directos",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Switch(
                  checked = useManualLiters,
                  onCheckedChange = { useManualLiters = it },
                )
              }
            }

            // Shape Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              PoolShape.entries.chunked(2).forEach { rowShapes ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  rowShapes.forEach { itemShape ->
                    val selected = shape == itemShape
                    Surface(
                      onClick = { shape = itemShape },
                      shape = MaterialTheme.shapes.medium,
                      color =
                        if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                      border =
                        BorderStroke(
                          if (selected) 1.5.dp else 1.dp,
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outlineVariant,
                        ),
                      modifier = Modifier.weight(1f).testTag("shape_${itemShape.name.lowercase()}"),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        PoolShapeBlueprint(
                          shape = itemShape,
                          strokeColor =
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                          fillColor = Color.Transparent,
                          modifier = Modifier.size(24.dp),
                        )
                        Text(
                          text = itemShape.label,
                          style = MaterialTheme.typography.labelLarge,
                          color =
                            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }
                  }
                }
              }
            }

            if (useManualLiters) {
              OutlinedTextField(
                value = manualLitersText,
                onValueChange = { manualLitersText = it },
                label = { Text("Volumen total (litros)") },
                suffix = { Text("L") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("manual_liters_input"),
              )
            } else {
              if (shape == PoolShape.CIRCULAR) {
                OutlinedTextField(
                  value = diameterText,
                  onValueChange = { diameterText = it },
                  label = { Text("Diámetro (metros)") },
                  suffix = { Text("m") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("pool_diameter_input"),
                )
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  OutlinedTextField(
                    value = lengthText,
                    onValueChange = { lengthText = it },
                    label = { Text("Largo (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("pool_length_input"),
                  )
                  OutlinedTextField(
                    value = widthText,
                    onValueChange = { widthText = it },
                    label = { Text("Ancho (m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("pool_width_input"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedTextField(
                  value = depthMinText,
                  onValueChange = { depthMinText = it },
                  label = { Text("Prof. mínima (m)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("pool_depth_min_input"),
                )
                OutlinedTextField(
                  value = depthMaxText,
                  onValueChange = { depthMaxText = it },
                  label = { Text("Prof. máxima (m)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("pool_depth_max_input"),
                )
              }
            }

            Button(
              onClick = { onSaveConfig(previewConfig) },
              enabled = previewConfig.liters > 0,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_pool_button"),
            ) {
              Icon(Icons.Default.Check, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Guardar piscina y actualizar dosis")
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun PoolShapeBlueprint(
  shape: PoolShape,
  strokeColor: Color,
  fillColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val pad = size.minDimension * 0.1f
    val w = size.width - pad * 2
    val h = size.height - pad * 2
    val stroke = Stroke(width = size.minDimension * 0.06f)

    when (shape) {
      PoolShape.RECTANGULAR -> {
        drawRoundRect(
          color = fillColor,
          topLeft = Offset(pad, pad + h * 0.12f),
          size = Size(w, h * 0.76f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        drawRoundRect(
          color = strokeColor,
          topLeft = Offset(pad, pad + h * 0.12f),
          size = Size(w, h * 0.76f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
          style = stroke,
        )
      }
      PoolShape.CIRCULAR -> {
        drawCircle(
          color = fillColor,
          radius = size.minDimension * 0.38f,
          center = center,
        )
        drawCircle(
          color = strokeColor,
          radius = size.minDimension * 0.38f,
          center = center,
          style = stroke,
        )
      }
      PoolShape.OVAL -> {
        drawOval(
          color = fillColor,
          topLeft = Offset(pad, pad + h * 0.16f),
          size = Size(w, h * 0.68f),
        )
        drawOval(
          color = strokeColor,
          topLeft = Offset(pad, pad + h * 0.16f),
          size = Size(w, h * 0.68f),
          style = stroke,
        )
      }
      PoolShape.KIDNEY -> {
        val path =
          Path().apply {
            moveTo(pad + w * 0.15f, pad + h * 0.3f)
            cubicTo(
              pad + w * 0.45f,
              pad + h * 0.02f,
              pad + w * 0.85f,
              pad + h * 0.1f,
              pad + w * 0.92f,
              pad + h * 0.48f,
            )
            cubicTo(
              pad + w * 0.98f,
              pad + h * 0.88f,
              pad + w * 0.55f,
              pad + h * 0.95f,
              pad + w * 0.38f,
              pad + h * 0.76f,
            )
            cubicTo(
              pad + w * 0.25f,
              pad + h * 0.62f,
              pad + w * 0.18f,
              pad + h * 0.85f,
              pad + w * 0.08f,
              pad + h * 0.68f,
            )
            cubicTo(
              pad + w * 0.0f,
              pad + h * 0.5f,
              pad + w * 0.02f,
              pad + h * 0.38f,
              pad + w * 0.15f,
              pad + h * 0.3f,
            )
            close()
          }
        drawPath(path = path, color = fillColor)
        drawPath(path = path, color = strokeColor, style = stroke)
      }
    }
  }
}

private fun parseDecimal(raw: String, fallback: Double): Double {
  val normalized = raw.trim().replace(',', '.')
  return normalized.toDoubleOrNull()?.coerceAtLeast(0.0) ?: fallback
}

private fun formatNumInput(value: Double): String {
  return if (value % 1.0 == 0.0) {
    value.toInt().toString()
  } else {
    String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
  }
}
