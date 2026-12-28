package com.rzlabs.pricehub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rzlabs.pricehub.model.ProductEntity
import com.rzlabs.pricehub.model.ProductType
import com.rzlabs.pricehub.ui.theme.TabularPriceFeatureSettings
import java.util.Locale

fun formatIntegerPrice(value: Int): String = String.format(Locale.US, "%,d", value)

fun brandMonogram(groupName: String): String {
  val parts = groupName.trim()
      .split(Regex("[\\s-]+"))
      .filter { it.isNotBlank() }
  if (parts.isEmpty()) return "?"
  return if (parts.size >= 2) {
    "${parts[0].first()}${parts[1].first()}".uppercase(Locale.US)
  } else {
    parts[0].take(2).uppercase(Locale.US)
  }
}

@Composable
fun BrandOrCategoryCard(
    groupName: String,
    itemCount: Int,
    productType: ProductType,
    columns: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
  val countLabel = "$itemCount ${
    if (productType == ProductType.PHONE) {
      if (itemCount == 1) "model" else "models"
    } else {
      if (itemCount == 1) "item" else "items"
    }
  }"

  Surface(
      onClick = onClick,
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
      modifier = modifier
          .fillMaxWidth()
          .testTag("group_card_${groupName.lowercase(Locale.US)}")
  ) {
    when {
      columns >= 3 -> {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
          GroupAvatar(
              groupName = groupName,
              productType = productType,
              size = 36.dp
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
              text = groupName,
              style = MaterialTheme.typography.titleSmall.copy(
                  color = MaterialTheme.colorScheme.onSurface
              ),
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
          Text(
              text = countLabel,
              style = MaterialTheme.typography.labelSmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
              ),
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
      }
      columns == 2 -> {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          GroupAvatar(
              groupName = groupName,
              productType = productType,
              size = 36.dp
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
                text = groupName,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
      else -> {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.weight(1f)
          ) {
            GroupAvatar(
                groupName = groupName,
                productType = productType,
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                  text = groupName,
                  style = MaterialTheme.typography.titleMedium.copy(
                      color = MaterialTheme.colorScheme.onSurface
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
              )
              Text(
                  text = countLabel,
                  style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Open $groupName",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun GroupAvatar(
    groupName: String,
    productType: ProductType,
    size: Dp
) {
  val icon = remember(groupName, productType) { iconForAccessoryCategory(groupName) }
  val monogram = remember(groupName) { brandMonogram(groupName) }

  Box(
      modifier = Modifier
          .size(size)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.secondaryContainer),
      contentAlignment = Alignment.Center
  ) {
    if (productType == ProductType.PHONE) {
      Text(
          text = monogram,
          style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSecondaryContainer
          ),
          maxLines = 1,
          softWrap = false
      )
    } else {
      Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.size(size * 0.5f)
      )
    }
  }
}

@Composable
fun ProductPriceRow(
    product: ProductEntity,
    currencySymbol: String,
    showGroupSubtitle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
  Surface(
      onClick = onClick,
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      modifier = modifier
          .fillMaxWidth()
          .testTag("product_card_${product.id}")
  ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
            text = product.title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (showGroupSubtitle) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
              text = product.groupName,
              style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
          text = "$currencySymbol${formatIntegerPrice(product.sellingPrice)}",
          style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              fontFeatureSettings = TabularPriceFeatureSettings,
              color = MaterialTheme.colorScheme.onSurface
          ),
          maxLines = 1,
          softWrap = false,
          modifier = Modifier.testTag("selling_price_${product.id}")
      )
    }
  }
}

@Composable
fun ProductPriceGridCard(
    product: ProductEntity,
    currencySymbol: String,
    showGroupSubtitle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
  Surface(
      onClick = onClick,
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      modifier = modifier
          .fillMaxWidth()
          .testTag("product_card_${product.id}")
  ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
      Column {
        if (showGroupSubtitle) {
          Text(
              text = product.groupName,
              style = MaterialTheme.typography.labelSmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
            text = product.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
          text = "$currencySymbol${formatIntegerPrice(product.sellingPrice)}",
          style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              fontFeatureSettings = TabularPriceFeatureSettings,
              color = MaterialTheme.colorScheme.primary
          ),
          maxLines = 1,
          softWrap = false,
          modifier = Modifier.testTag("selling_price_${product.id}")
      )
    }
  }
}

private fun iconForAccessoryCategory(groupName: String): ImageVector {
  return when (groupName.trim().lowercase(Locale.US)) {
    "chargers" -> Icons.Outlined.Power
    "cables" -> Icons.Outlined.Cable
    "batteries" -> Icons.Outlined.BatteryChargingFull
    "storage" -> Icons.Outlined.Memory
    "audio" -> Icons.Outlined.Headphones
    else -> Icons.Outlined.Category
  }
}
