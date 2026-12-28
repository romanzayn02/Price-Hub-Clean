package com.rzlabs.pricehub.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import com.rzlabs.pricehub.data.SyncPreferences
import com.rzlabs.pricehub.data.SyncSettings
import com.rzlabs.pricehub.model.AccentPreset
import com.rzlabs.pricehub.model.AppThemeMode
import com.rzlabs.pricehub.model.GroupSortOption
import com.rzlabs.pricehub.model.RoundingRule
import com.rzlabs.pricehub.model.SortOption
import com.rzlabs.pricehub.network.GoogleDocFileSummary
import com.rzlabs.pricehub.ui.theme.LocalSemanticColors
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    syncSettings: SyncSettings,
    isOnline: Boolean,
    isSyncing: Boolean,
    recentDriveDocs: List<GoogleDocFileSummary>,
    statusBannerMessage: String?,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    statusBannerIsError: Boolean = false,
    onBack: () -> Unit,
    onDismissStatusBanner: () -> Unit,
    onUpdateShopTitle: (String) -> Unit,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onUpdateUseDynamicColor: (Boolean) -> Unit,
    onUpdateAccentPreset: (AccentPreset) -> Unit,
    onUpdateProfitRules: (Int, Int, RoundingRule) -> Unit,
    onRecalculateAllPrices: (Int, Int, RoundingRule) -> Unit,
    onUpdateLayoutPreferences: (Int, Int) -> Unit,
    onUpdateHideBuyingInDetails: (Boolean) -> Unit,
    onUpdateCurrencySymbol: (String) -> Unit,
    onUpdateDefaultSort: (SortOption) -> Unit,
    onUpdateBrandSort: (GroupSortOption) -> Unit,
    onRequestGoogleOAuth: () -> Unit,
    onUpdateManualToken: (String) -> Unit,
    onUpdateDocUrlOrId: (String) -> Unit,
    onPullFromGoogleDoc: (String) -> Unit,
    onPushToGoogleDoc: (String) -> Unit,
    onCreateNewGoogleDoc: (String) -> Unit,
    onListRecentDriveDocs: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onImportCustomJson: (String) -> Unit,
    onExportCatalogJson: ((String) -> Unit) -> Unit,
    onClearAllProducts: () -> Unit
) {
  val context = LocalContext.current
  val semantic = LocalSemanticColors.current
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
  val systemDark = isSystemInDarkTheme()
  val isDark = when (syncSettings.themeMode) {
    AppThemeMode.SYSTEM -> systemDark
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
  }

  var shopTitleInput by remember(syncSettings.shopTitle) {
    mutableStateOf(syncSettings.shopTitle)
  }
  var docInput by remember(syncSettings.googleDocId) {
    mutableStateOf(syncSettings.googleDocId)
  }
  var phoneMarginText by remember {
    mutableStateOf(syncSettings.phoneMarginPercent.toString())
  }
  var accMarginText by remember {
    mutableStateOf(syncSettings.accessoryMarginPercent.toString())
  }
  var selectedRounding by remember(syncSettings.roundingRule) {
    mutableStateOf(syncSettings.roundingRule)
  }
  var showOAuthDiagnostics by remember { mutableStateOf(false) }
  var showManualTokenField by remember { mutableStateOf(false) }
  var showTokenPlaintext by remember { mutableStateOf(false) }
  var manualTokenInput by remember(syncSettings.oauthAccessToken) {
    mutableStateOf(syncSettings.oauthAccessToken)
  }
  var showJsonImportBox by remember { mutableStateOf(false) }
  var rawJsonInput by remember { mutableStateOf("") }
  var localFeedback by remember { mutableStateOf<String?>(null) }
  var showRecalculateConfirm by remember { mutableStateOf(false) }
  var showClearDataConfirm by remember { mutableStateOf(false) }

  LaunchedEffect(statusBannerMessage) {
    if (statusBannerMessage != null) {
      localFeedback = null
    }
  }

  LaunchedEffect(localFeedback) {
    if (localFeedback != null) {
      delay(2_800L)
      localFeedback = null
    }
  }

  LaunchedEffect(syncSettings.phoneMarginPercent) {
    if (phoneMarginText.isNotEmpty() && phoneMarginText.toIntOrNull() != syncSettings.phoneMarginPercent) {
      phoneMarginText = syncSettings.phoneMarginPercent.toString()
    }
  }

  LaunchedEffect(syncSettings.accessoryMarginPercent) {
    if (accMarginText.isNotEmpty() && accMarginText.toIntOrNull() != syncSettings.accessoryMarginPercent) {
      accMarginText = syncSettings.accessoryMarginPercent.toString()
    }
  }

  LaunchedEffect(shopTitleInput) {
    delay(300)
    val normalized = shopTitleInput.ifBlank { "Price Hub" }
    if (normalized != syncSettings.shopTitle) {
      onUpdateShopTitle(shopTitleInput)
    }
  }

  LaunchedEffect(docInput) {
    delay(300)
    if (SyncPreferences.extractDocumentId(docInput) != syncSettings.googleDocId) {
      onUpdateDocUrlOrId(docInput)
    }
  }

  val hasToken = syncSettings.oauthAccessToken.isNotBlank()
  val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

  Scaffold(
      modifier = Modifier
          .fillMaxSize()
          .nestedScroll(scrollBehavior.nestedScrollConnection),
      containerColor = MaterialTheme.colorScheme.surface,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
              snackbarData = data,
              containerColor = if (statusBannerIsError) {
                MaterialTheme.colorScheme.errorContainer
              } else {
                MaterialTheme.colorScheme.inverseSurface
              },
              contentColor = if (statusBannerIsError) {
                MaterialTheme.colorScheme.onErrorContainer
              } else {
                MaterialTheme.colorScheme.inverseOnSurface
              },
              actionColor = if (statusBannerIsError) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.inversePrimary
              }
          )
        }
      },
      topBar = {
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = {
              IconButton(
                  onClick = onBack,
                  modifier = Modifier.testTag("settings_back_button")
              ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            scrollBehavior = scrollBehavior
        )
      }
  ) { innerPadding ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
    ) {
      Column(
          modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 760.dp)
      ) {
        AnimatedVisibility(visible = isSyncing) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        AnimatedVisibility(visible = !isOnline) {
          Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 6.dp)
          ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                  imageVector = Icons.Outlined.CloudOff,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
              )
              Text(
                  text = "Offline mode — cloud sync, recalculation, and data reset are disabled.",
                  style = MaterialTheme.typography.bodySmall
              )
            }
          }
        }

        AnimatedVisibility(visible = !localFeedback.isNullOrBlank()) {
          Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 6.dp)
                  .clickable {
                    localFeedback = null
                    onDismissStatusBanner()
                  }
          ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                  imageVector = Icons.Outlined.CloudDone,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
              )
              Text(
                  text = localFeedback.orEmpty(),
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.weight(1f)
              )
            }
          }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
          // 1. APPEARANCE
          SettingsSectionGroup(title = "Appearance") {
            Text(
                text = "Theme",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              AppThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = syncSettings.themeMode == mode,
                    onClick = { onUpdateThemeMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = AppThemeMode.entries.size
                    ),
                    label = {
                      Text(
                          text = mode.label,
                          maxLines = 1,
                          softWrap = false
                      )
                    }
                )
              }
            }

            if (supportsDynamicColor) {
              Spacer(modifier = Modifier.height(14.dp))
              SettingsSwitchRow(
                  title = "Dynamic color",
                  subtitle = "Match wallpaper colors (Material You)",
                  checked = syncSettings.useDynamicColor,
                  onCheckedChange = onUpdateUseDynamicColor
              )
            }

            if (!syncSettings.useDynamicColor || !supportsDynamicColor) {
              Spacer(modifier = Modifier.height(14.dp))
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                    text = "Color palette",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = syncSettings.accentPreset.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
              ) {
                AccentPreset.entries.forEach { preset ->
                  val swatchColor = Color(if (isDark) preset.darkHex else preset.hex)
                  val selected = syncSettings.accentPreset == preset
                  Box(
                      modifier = Modifier
                          .size(44.dp)
                          .clip(CircleShape)
                          .then(
                              if (selected) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                              } else {
                                Modifier
                              }
                          )
                          .padding(if (selected) 4.dp else 2.dp)
                          .clip(CircleShape)
                          .background(swatchColor)
                          .clickable { onUpdateAccentPreset(preset) },
                      contentAlignment = Alignment.Center
                  ) {
                    if (selected) {
                      Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = preset.label,
                          tint = if (isDark) Color(0xFF111318) else Color.White,
                          modifier = Modifier.size(18.dp)
                      )
                    }
                  }
                }
              }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Brand grid columns",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            val brandColumnOptions = listOf(1 to "1 Col", 2 to "2 Cols", 3 to "3 Cols")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              brandColumnOptions.forEachIndexed { index, (cols, label) ->
                SegmentedButton(
                    selected = syncSettings.brandGridColumns == cols,
                    onClick = { onUpdateLayoutPreferences(cols, syncSettings.productGridColumns) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = brandColumnOptions.size
                    ),
                    label = { Text(label, maxLines = 1, softWrap = false) }
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Product layout",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            val productColumnOptions = listOf(1 to "List", 2 to "2-Col Grid")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              productColumnOptions.forEachIndexed { index, (cols, label) ->
                SegmentedButton(
                    selected = syncSettings.productGridColumns == cols,
                    onClick = { onUpdateLayoutPreferences(syncSettings.brandGridColumns, cols) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = productColumnOptions.size
                    ),
                    label = { Text(label, maxLines = 1, softWrap = false) }
                )
              }
            }
          }

          // 2. PRICING RULES
          SettingsSectionGroup(title = "Pricing rules") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              OutlinedTextField(
                  value = phoneMarginText,
                  onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    phoneMarginText = filtered
                    filtered.toIntOrNull()?.let { p ->
                      onUpdateProfitRules(
                          p,
                          accMarginText.toIntOrNull() ?: syncSettings.accessoryMarginPercent,
                          selectedRounding
                      )
                    }
                  },
                  label = { Text("Phone margin %") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.weight(1f)
              )

              OutlinedTextField(
                  value = accMarginText,
                  onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(3)
                    accMarginText = filtered
                    filtered.toIntOrNull()?.let { a ->
                      onUpdateProfitRules(
                          phoneMarginText.toIntOrNull() ?: syncSettings.phoneMarginPercent,
                          a,
                          selectedRounding
                      )
                    }
                  },
                  label = { Text("Accessory margin %") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Rounding rule",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              RoundingRule.entries.forEach { rule ->
                FilterChip(
                    selected = selectedRounding == rule,
                    onClick = {
                      selectedRounding = rule
                      val p = phoneMarginText.toIntOrNull() ?: syncSettings.phoneMarginPercent
                      val a = accMarginText.toIntOrNull() ?: syncSettings.accessoryMarginPercent
                      onUpdateProfitRules(p, a, rule)
                    },
                    label = { Text(rule.label) }
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = { showRecalculateConfirm = true },
                enabled = isOnline && !isSyncing,
                modifier = Modifier.fillMaxWidth()
            ) {
              Text("Recalculate all product prices")
            }
          }

          // 3. SHOP & DISPLAY
          SettingsSectionGroup(title = "Shop & display") {
            OutlinedTextField(
                value = shopTitleInput,
                onValueChange = { shopTitleInput = it },
                label = { Text("Shop name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Currency symbol",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              listOf("৳", "Tk ", "$", "₹", "€", "").forEach { sym ->
                FilterChip(
                    selected = syncSettings.currencySymbol == sym,
                    onClick = { onUpdateCurrencySymbol(sym) },
                    label = { Text(sym.ifEmpty { "None" }) }
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Brand sort order",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              GroupSortOption.entries.forEach { option ->
                FilterChip(
                    selected = syncSettings.brandSortOption == option,
                    onClick = { onUpdateBrandSort(option) },
                    label = { Text(option.label) }
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Default product sort",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              SortOption.entries.forEach { option ->
                FilterChip(
                    selected = syncSettings.defaultSortOption == option,
                    onClick = { onUpdateDefaultSort(option) },
                    label = { Text(option.label) }
                )
              }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            SettingsSwitchRow(
                title = "Hide buying cost by default",
                subtitle = "Require tapping Reveal in product details",
                checked = syncSettings.hideBuyingCostInDetails,
                onCheckedChange = onUpdateHideBuyingInDetails
            )
          }

          // 4. GOOGLE DOCS SYNC & DATA
          SettingsSectionGroup(title = "Google Docs sync & data") {
            Text(
                text = syncSettings.lastSyncMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            if (syncSettings.lastSyncedTimestamp > 0L) {
              val formattedTime = remember(syncSettings.lastSyncedTimestamp) {
                SimpleDateFormat("MMM d, h:mm a", Locale.US)
                    .format(Date(syncSettings.lastSyncedTimestamp))
              }
              Text(
                  text = "Last synced $formattedTime",
                  style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                  ),
                  modifier = Modifier.padding(top = 2.dp)
              )
            }

            if (syncSettings.signedInEmail.isNotBlank()) {
              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = semantic.positiveContainer,
                  contentColor = semantic.onPositiveContainer,
                  modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp)
                  )
                  Text(
                      text = "Signed in as ${syncSettings.signedInEmail}",
                      style = MaterialTheme.typography.labelLarge,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Button(
                  onClick = onRequestGoogleOAuth,
                  enabled = isOnline && !isSyncing,
                  modifier = Modifier
                      .weight(1f)
                      .testTag("btn_authorize_google")
              ) {
                Text(
                    text = when {
                      hasToken -> "Refresh access"
                      syncSettings.signedInEmail.isNotBlank() -> "Authorize Docs"
                      else -> "Sign in with Google"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
              }

              if (hasToken) {
                FilledTonalButton(
                    onClick = onListRecentDriveDocs,
                    enabled = isOnline && !isSyncing
                ) {
                  Icon(
                      imageVector = Icons.Outlined.FolderOpen,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Pick Doc")
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
              TextButton(onClick = { showOAuthDiagnostics = !showOAuthDiagnostics }) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showOAuthDiagnostics) "Hide SHA-1" else "OAuth setup info")
              }

              TextButton(onClick = { showManualTokenField = !showManualTokenField }) {
                Icon(
                    imageVector = Icons.Outlined.Key,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showManualTokenField) "Hide token" else "Paste token")
              }
            }

            AnimatedVisibility(visible = showOAuthDiagnostics) {
              val sha1 = remember(context) { getAppSigningSha1(context) }
              Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  modifier = Modifier
                      .fillMaxWidth()
                      .padding(bottom = 10.dp)
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                      text = "Register in Google Cloud Console",
                      style = MaterialTheme.typography.labelLarge
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                      text = "Package: ${context.packageName}",
                      style = MaterialTheme.typography.bodySmall
                  )
                  Text(
                      text = "SHA-1: $sha1",
                      style = MaterialTheme.typography.bodySmall.copy(
                          fontFamily = FontFamily.Monospace
                      )
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  OutlinedButton(
                      onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("App SHA-1", sha1))
                        localFeedback = "Copied SHA-1 fingerprint"
                      }
                  ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy SHA-1")
                  }
                }
              }
            }

            AnimatedVisibility(visible = showManualTokenField) {
              Column(modifier = Modifier.padding(bottom = 10.dp)) {
                OutlinedTextField(
                    value = manualTokenInput,
                    onValueChange = { manualTokenInput = it },
                    label = { Text("OAuth2 bearer token") },
                    singleLine = true,
                    visualTransformation = if (showTokenPlaintext) {
                      VisualTransformation.None
                    } else {
                      PasswordVisualTransformation()
                    },
                    trailingIcon = {
                      IconButton(onClick = { showTokenPlaintext = !showTokenPlaintext }) {
                        Icon(
                            imageVector = if (showTokenPlaintext) {
                              Icons.Outlined.VisibilityOff
                            } else {
                              Icons.Outlined.Visibility
                            },
                            contentDescription = if (showTokenPlaintext) "Hide token" else "Show token"
                        )
                      }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                FilledTonalButton(
                    onClick = {
                      onUpdateManualToken(manualTokenInput)
                      localFeedback = "Saved OAuth access token"
                    },
                    enabled = isOnline && !isSyncing,
                    modifier = Modifier.align(Alignment.End)
                ) {
                  Text("Save token")
                }
              }
            }

            AnimatedVisibility(visible = recentDriveDocs.isNotEmpty()) {
              Column(modifier = Modifier.padding(bottom = 10.dp)) {
                Text(
                    text = "Recent Google Docs",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                recentDriveDocs.take(5).forEach { doc ->
                  Surface(
                      onClick = {
                        docInput = doc.id
                        onUpdateDocUrlOrId(doc.id)
                        localFeedback = "Selected \"${doc.name}\""
                      },
                      shape = RoundedCornerShape(10.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                          .fillMaxWidth()
                          .padding(vertical = 3.dp)
                  ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Icon(
                          imageVector = Icons.Outlined.Description,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(18.dp)
                      )
                      Text(
                          text = doc.name,
                          style = MaterialTheme.typography.bodyMedium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f)
                      )
                      if (doc.isShared) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                          Text(
                              text = "Shared",
                              style = MaterialTheme.typography.labelSmall,
                              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            OutlinedTextField(
                value = docInput,
                onValueChange = { docInput = it },
                label = { Text("Google Doc URL or ID") },
                placeholder = { Text("https://docs.google.com/document/d/…") },
                supportingText = if (docInput.isNotBlank()) {
                  {
                    Text(
                        text = "ID: ${SyncPreferences.extractDocumentId(docInput)}",
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                  }
                } else {
                  null
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_google_doc_id")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FilledTonalButton(
                  onClick = { onPullFromGoogleDoc(docInput) },
                  enabled = isOnline && !isSyncing && docInput.isNotBlank(),
                  modifier = Modifier
                      .weight(1f)
                      .testTag("btn_pull_doc")
              ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pull Doc")
              }

              FilledTonalButton(
                  onClick = { onPushToGoogleDoc(docInput) },
                  enabled = isOnline && !isSyncing && docInput.isNotBlank(),
                  modifier = Modifier
                      .weight(1f)
                      .testTag("btn_push_doc")
              ) {
                Icon(
                    imageVector = Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Push Doc")
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { onCreateNewGoogleDoc(syncSettings.shopTitle + " - Catalog") },
                enabled = isOnline && !isSyncing,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_create_new_doc")
            ) {
              Icon(
                  imageVector = Icons.AutoMirrored.Outlined.NoteAdd,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Create new Google Doc")
            }

            Spacer(modifier = Modifier.height(12.dp))

            SettingsSwitchRow(
                title = "Auto-sync on edit",
                subtitle = "Push changes automatically when saving products",
                checked = syncSettings.autoSyncOnEdit,
                onCheckedChange = onToggleAutoSync
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Backup & reset",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                  onClick = {
                    onExportCatalogJson { json ->
                      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                      clipboard.setPrimaryClip(ClipData.newPlainText("Catalog JSON", json))
                      localFeedback = "Copied catalog JSON to clipboard"
                    }
                  },
                  modifier = Modifier.weight(1f)
              ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy JSON")
              }

              OutlinedButton(
                  onClick = { showJsonImportBox = !showJsonImportBox },
                  modifier = Modifier.weight(1f)
              ) {
                Icon(
                    imageVector = Icons.Outlined.ContentPaste,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import JSON")
              }
            }

            AnimatedVisibility(visible = showJsonImportBox) {
              Column(modifier = Modifier.padding(top = 10.dp)) {
                OutlinedTextField(
                    value = rawJsonInput,
                    onValueChange = { rawJsonInput = it },
                    label = { Text("Paste catalog JSON") },
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                      if (rawJsonInput.isNotBlank()) {
                        onImportCustomJson(rawJsonInput)
                        showJsonImportBox = false
                        rawJsonInput = ""
                      }
                    },
                    enabled = isOnline && !isSyncing && rawJsonInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                  Text("Import JSON")
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showClearDataConfirm = true },
                enabled = isOnline && !isSyncing,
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
                    .fillMaxWidth()
                    .testTag("btn_clear_database")
            ) {
              Icon(
                  imageVector = Icons.Outlined.DeleteSweep,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Clear local data")
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }

  if (showRecalculateConfirm) {
    val p = phoneMarginText.toIntOrNull() ?: syncSettings.phoneMarginPercent
    val a = accMarginText.toIntOrNull() ?: syncSettings.accessoryMarginPercent
    AlertDialog(
        onDismissRequest = { showRecalculateConfirm = false },
        title = { Text("Recalculate all prices?") },
        text = {
          Text(
              "This overwrites custom selling prices for all existing products using +$p% (phones) and +$a% (accessories) with ${selectedRounding.label}."
          )
        },
        confirmButton = {
          TextButton(
              onClick = {
                showRecalculateConfirm = false
                onRecalculateAllPrices(p, a, selectedRounding)
              }
          ) {
            Text("Recalculate")
          }
        },
        dismissButton = {
          TextButton(onClick = { showRecalculateConfirm = false }) {
            Text("Cancel")
          }
        }
    )
  }

  if (showClearDataConfirm) {
    AlertDialog(
        onDismissRequest = { showClearDataConfirm = false },
        title = { Text("Clear local data?") },
        text = {
          Text(
              "This removes all phones and accessories from this device. Your Google Doc will not be deleted."
          )
        },
        confirmButton = {
          TextButton(
              onClick = {
                showClearDataConfirm = false
                onClearAllProducts()
              },
              colors = ButtonDefaults.textButtonColors(
                  contentColor = MaterialTheme.colorScheme.error
              )
          ) {
            Text("Clear all")
          }
        },
        dismissButton = {
          TextButton(onClick = { showClearDataConfirm = false }) {
            Text("Cancel")
          }
        }
    )
  }
}

@Composable
private fun SettingsSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            color = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        content()
      }
    }
  }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge.copy(
              color = MaterialTheme.colorScheme.onSurface
          )
      )
      Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
          )
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange
    )
  }
}

private fun getAppSigningSha1(context: Context): String {
  return try {
    val sigBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val info = context.packageManager.getPackageInfo(
          context.packageName,
          PackageManager.GET_SIGNING_CERTIFICATES
      )
      info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
      @Suppress("DEPRECATION")
      val info = context.packageManager.getPackageInfo(
          context.packageName,
          PackageManager.GET_SIGNATURES
      )
      @Suppress("DEPRECATION")
      info.signatures?.firstOrNull()?.toByteArray()
    }
    if (sigBytes == null) {
      "Unavailable"
    } else {
      MessageDigest.getInstance("SHA-1")
          .digest(sigBytes)
          .joinToString(":") { "%02X".format(it) }
    }
  } catch (_: Exception) {
    "Unavailable"
  }
}
