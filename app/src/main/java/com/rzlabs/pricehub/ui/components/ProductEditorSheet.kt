package com.rzlabs.pricehub.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rzlabs.pricehub.model.PricingCalculator
import com.rzlabs.pricehub.model.ProductEntity
import com.rzlabs.pricehub.model.ProductType
import com.rzlabs.pricehub.model.RoundingRule
import com.rzlabs.pricehub.ui.theme.LocalSemanticColors
import com.rzlabs.pricehub.ui.theme.TabularPriceFeatureSettings
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsSheet(
    product: ProductEntity,
    currencySymbol: String,
    hideBuyingCostByDefault: Boolean = false,
    isOnline: Boolean = true,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val semantic = LocalSemanticColors.current
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var costRevealed by remember(product.id, hideBuyingCostByDefault) {
    mutableStateOf(!hideBuyingCostByDefault)
  }

  ModalBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = sheetState,
      dragHandle = { BottomSheetDefaults.DragHandle() },
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      contentColor = MaterialTheme.colorScheme.onSurface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 24.dp)
    ) {
      Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
          Text(
              text = "${product.productType.displayName} · ${product.groupName}",
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close details",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
          text = product.title,
          style = MaterialTheme.typography.headlineSmall.copy(
              color = MaterialTheme.colorScheme.onSurface
          )
      )

      Spacer(modifier = Modifier.height(20.dp))

      Text(
          text = "Selling price",
          style = MaterialTheme.typography.labelMedium.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
          )
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
          text = "$currencySymbol${formatIntegerPrice(product.sellingPrice)}",
          style = MaterialTheme.typography.displaySmall.copy(
              fontWeight = FontWeight.SemiBold,
              fontFeatureSettings = TabularPriceFeatureSettings,
              color = MaterialTheme.colorScheme.onSurface
          )
      )

      Spacer(modifier = Modifier.height(20.dp))

      Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier
              .fillMaxWidth()
              .clickable { costRevealed = !costRevealed }
              .testTag("details_cost_card")
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
                text = "Cost & profit",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                  imageVector = if (costRevealed) {
                    Icons.Outlined.VisibilityOff
                  } else {
                    Icons.Outlined.Visibility
                  },
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp)
              )
              Text(
                  text = if (costRevealed) "Hide" else "Reveal",
                  style = MaterialTheme.typography.labelLarge.copy(
                      color = MaterialTheme.colorScheme.primary
                  )
              )
            }
          }

          AnimatedVisibility(visible = costRevealed) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Spacer(modifier = Modifier.height(12.dp))
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text(
                      text = "Buying cost",
                      style = MaterialTheme.typography.bodySmall.copy(
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                      text = "$currencySymbol${formatIntegerPrice(product.buyingPrice)}",
                      style = MaterialTheme.typography.titleLarge.copy(
                          fontFeatureSettings = TabularPriceFeatureSettings,
                          color = MaterialTheme.colorScheme.onSurface
                      )
                  )
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                      text = "Net profit",
                      style = MaterialTheme.typography.bodySmall.copy(
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  val sign = if (product.profit >= 0) "+" else ""
                  Text(
                      text = "$sign$currencySymbol${formatIntegerPrice(product.profit)} (${
                        String.format(Locale.US, "%.1f", product.profitPercentage)
                      }%)",
                      style = MaterialTheme.typography.titleLarge.copy(
                          fontFeatureSettings = TabularPriceFeatureSettings,
                          color = if (product.profit >= 0) {
                            semantic.positive
                          } else {
                            MaterialTheme.colorScheme.error
                          }
                      )
                  )
                }
              }
            }
          }
        }
      }

      if (!isOnline) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
          Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Offline — reconnect to edit or delete items.",
                style = MaterialTheme.typography.bodySmall
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            enabled = isOnline,
            border = BorderStroke(
                1.dp,
                if (isOnline) {
                  MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                } else {
                  MaterialTheme.colorScheme.outlineVariant
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("details_delete_button")
        ) {
          Icon(
              imageVector = Icons.Outlined.Delete,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Delete")
        }

        Button(
            onClick = onEditClick,
            enabled = isOnline,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("details_edit_button")
        ) {
          Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (isOnline) "Edit product" else "Offline")
        }
      }
    }
  }

  if (showDeleteConfirm) {
    AlertDialog(
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text("Delete product?") },
        text = { Text("Remove \"${product.title}\" from your catalog and synced Google Doc?") },
        confirmButton = {
          TextButton(
              onClick = {
                showDeleteConfirm = false
                onDeleteClick()
              },
              colors = ButtonDefaults.textButtonColors(
                  contentColor = MaterialTheme.colorScheme.error
              )
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          TextButton(onClick = { showDeleteConfirm = false }) {
            Text("Cancel")
          }
        }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductEditorSheet(
    initialProduct: ProductEntity?,
    defaultProductType: ProductType,
    prefilledGroupName: String?,
    existingPhoneBrands: List<String>,
    existingAccessoryCategories: List<String>,
    phoneMarginPercent: Int,
    accessoryMarginPercent: Int,
    roundingRule: RoundingRule,
    currencySymbol: String,
    isOnline: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val semantic = LocalSemanticColors.current
  val isEditing = initialProduct != null

  var selectedType by remember(initialProduct, defaultProductType) {
    mutableStateOf(initialProduct?.productType ?: defaultProductType)
  }
  var groupName by remember(initialProduct, prefilledGroupName) {
    mutableStateOf(
        initialProduct?.groupName
            ?: prefilledGroupName
            ?: if (selectedType == ProductType.PHONE) {
              existingPhoneBrands.firstOrNull().orEmpty()
            } else {
              existingAccessoryCategories.firstOrNull().orEmpty()
            }
    )
  }
  var title by remember(initialProduct) {
    mutableStateOf(initialProduct?.title ?: "")
  }
  var buyingPriceText by remember(initialProduct) {
    mutableStateOf(initialProduct?.buyingPrice?.takeIf { it > 0 }?.toString() ?: "")
  }
  var autoCalculateSelling by remember(initialProduct) {
    mutableStateOf(initialProduct == null)
  }
  var sellingPriceText by remember(initialProduct) {
    mutableStateOf(initialProduct?.sellingPrice?.takeIf { it > 0 }?.toString() ?: "")
  }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  val activeMarginPercent = if (selectedType == ProductType.PHONE) {
    phoneMarginPercent
  } else {
    accessoryMarginPercent
  }

  val buyingPriceInt = buyingPriceText.trim().toIntOrNull() ?: 0
  val formulaSellingPrice = remember(buyingPriceInt, selectedType, activeMarginPercent, roundingRule) {
    PricingCalculator.calculateSellingPrice(
        buyingPrice = buyingPriceInt,
        type = selectedType,
        customMarginPercent = activeMarginPercent,
        roundingRule = roundingRule
    )
  }
  val rawMarginValue = remember(buyingPriceInt, selectedType, activeMarginPercent) {
    PricingCalculator.calculateRawWithMargin(
        buyingPrice = buyingPriceInt,
        type = selectedType,
        customMarginPercent = activeMarginPercent
    )
  }

  val effectiveSellingPriceText = if (autoCalculateSelling) {
    if (buyingPriceInt > 0) formulaSellingPrice.toString() else ""
  } else {
    sellingPriceText
  }

  val availableGroups = if (selectedType == ProductType.PHONE) {
    existingPhoneBrands
  } else {
    existingAccessoryCategories
  }

  ModalBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = sheetState,
      dragHandle = { BottomSheetDefaults.DragHandle() },
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      contentColor = MaterialTheme.colorScheme.onSurface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .imePadding()
            .navigationBarsPadding()
            .padding(bottom = 24.dp)
    ) {
      Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
              text = if (isEditing) "Edit product" else "Add product",
              style = MaterialTheme.typography.titleLarge.copy(
                  color = MaterialTheme.colorScheme.onSurface
              )
          )
          Text(
              text = "+$activeMarginPercent% margin · ${roundingRule.label}",
              style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
              )
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ProductType.entries.forEachIndexed { index, type ->
          val marginForType = if (type == ProductType.PHONE) phoneMarginPercent else accessoryMarginPercent
          SegmentedButton(
              selected = selectedType == type,
              onClick = {
                selectedType = type
                if (!isEditing && prefilledGroupName == null) {
                  groupName = if (type == ProductType.PHONE) {
                    existingPhoneBrands.firstOrNull().orEmpty()
                  } else {
                    existingAccessoryCategories.firstOrNull().orEmpty()
                  }
                }
              },
              shape = SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = ProductType.entries.size
              ),
              modifier = Modifier.testTag("type_selector_${type.key.lowercase(Locale.US)}"),
              label = {
                Text(
                    text = "${type.displayName} (+$marginForType%)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
              }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (availableGroups.isNotEmpty()) {
        Text(
            text = if (selectedType == ProductType.PHONE) "Phone brand" else "Accessory category",
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          availableGroups.take(12).forEach { existingGroup ->
            FilterChip(
                selected = groupName.equals(existingGroup, ignoreCase = true),
                onClick = { groupName = existingGroup },
                label = { Text(existingGroup) }
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      OutlinedTextField(
          value = groupName,
          onValueChange = { groupName = it },
          label = {
            Text(
                if (selectedType == ProductType.PHONE) {
                  "Brand name"
                } else {
                  "Category name"
                }
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier
              .fillMaxWidth()
              .testTag("input_group_name")
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
          value = title,
          onValueChange = {
            title = it
            errorMessage = null
          },
          label = {
            Text(if (selectedType == ProductType.PHONE) "Phone model name" else "Accessory name")
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier
              .fillMaxWidth()
              .testTag("input_product_title")
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
          value = buyingPriceText,
          onValueChange = { newVal ->
            val filtered = newVal.filter { it.isDigit() }.take(8)
            buyingPriceText = filtered
            errorMessage = null
            if (autoCalculateSelling) {
              val b = filtered.toIntOrNull() ?: 0
              sellingPriceText = if (b > 0) {
                PricingCalculator.calculateSellingPrice(
                    buyingPrice = b,
                    type = selectedType,
                    customMarginPercent = activeMarginPercent,
                    roundingRule = roundingRule
                ).toString()
              } else {
                ""
              }
            }
          },
          label = { Text("Buying price ($currencySymbol)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier
              .fillMaxWidth()
              .testTag("input_buying_price")
      )

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
          Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                  text = "Auto-calculate selling price",
                  style = MaterialTheme.typography.bodyLarge.copy(
                      color = MaterialTheme.colorScheme.onSurface
                  )
              )
              Text(
                  text = "+$activeMarginPercent% · ${roundingRule.label}",
                  style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = autoCalculateSelling,
                onCheckedChange = { enabled ->
                  autoCalculateSelling = enabled
                  if (enabled && buyingPriceInt > 0) {
                    sellingPriceText = formulaSellingPrice.toString()
                  }
                },
                modifier = Modifier.testTag("switch_auto_price")
            )
          }

          if (buyingPriceInt > 0) {
            val formulaProfit = formulaSellingPrice - buyingPriceInt
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$currencySymbol$buyingPriceInt + $activeMarginPercent% = $currencySymbol${
                  String.format(Locale.US, "%.1f", rawMarginValue)
                } → $currencySymbol$formulaSellingPrice (+$currencySymbol$formulaProfit)",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = TabularPriceFeatureSettings,
                    color = semantic.positive
                ),
                modifier = Modifier.testTag("formula_preview_text")
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
          value = effectiveSellingPriceText,
          onValueChange = { newVal ->
            autoCalculateSelling = false
            sellingPriceText = newVal.filter { it.isDigit() }.take(8)
            errorMessage = null
          },
          label = {
            Text(
                if (autoCalculateSelling) "Selling price ($currencySymbol) · Auto"
                else "Selling price ($currencySymbol) · Custom"
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier
              .fillMaxWidth()
              .testTag("input_selling_price")
      )

      AnimatedVisibility(visible = errorMessage != null) {
        Text(
            text = errorMessage.orEmpty(),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
          onClick = {
            if (!isOnline) {
              errorMessage = "Cannot save while offline. Connect to the internet to continue."
              return@Button
            }
            val cleanGroup = groupName.trim()
            val cleanTitle = title.trim()
            val buyVal = buyingPriceText.trim().toIntOrNull() ?: 0
            val sellVal = effectiveSellingPriceText.trim().toIntOrNull() ?: 0

            if (cleanGroup.isEmpty()) {
              errorMessage = "Enter a brand or category."
              return@Button
            }
            if (cleanTitle.isEmpty()) {
              errorMessage = "Enter a model or product name."
              return@Button
            }
            if (buyVal <= 0 && sellVal <= 0) {
              errorMessage = "Enter a buying price or selling price greater than 0."
              return@Button
            }
            val finalSelling = if (sellVal > 0) {
              sellVal
            } else {
              PricingCalculator.calculateSellingPrice(
                  buyingPrice = buyVal,
                  type = selectedType,
                  customMarginPercent = activeMarginPercent,
                  roundingRule = roundingRule
              )
            }

            val id = initialProduct?.id?.takeIf { it.isNotBlank() }
                ?: "${selectedType.idPrefix}_${cleanGroup.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")}_${System.currentTimeMillis()}"
            onSave(
                ProductEntity(
                    id = id,
                    type = selectedType.key,
                    groupName = cleanGroup,
                    title = cleanTitle,
                    buyingPrice = buyVal,
                    sellingPrice = finalSelling,
                    updatedAt = System.currentTimeMillis()
                )
            )
            onDismiss()
          },
          enabled = isOnline,
          modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("save_product_button")
      ) {
        Text(
            text = when {
              !isOnline -> "Offline"
              isEditing -> "Save changes"
              else -> "Add product"
            }
        )
      }
    }
  }
}
