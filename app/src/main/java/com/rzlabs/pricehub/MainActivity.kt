package com.rzlabs.pricehub

import android.accounts.Account
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.rzlabs.pricehub.model.AppThemeMode
import com.rzlabs.pricehub.model.GroupSortOption
import com.rzlabs.pricehub.model.ProductEntity
import com.rzlabs.pricehub.model.SortOption
import com.rzlabs.pricehub.ui.CatalogTab
import com.rzlabs.pricehub.ui.CatalogUiState
import com.rzlabs.pricehub.ui.CatalogViewModel
import com.rzlabs.pricehub.ui.components.BrandOrCategoryCard
import com.rzlabs.pricehub.ui.components.ProductDetailsSheet
import com.rzlabs.pricehub.ui.components.ProductEditorSheet
import com.rzlabs.pricehub.ui.components.ProductPriceGridCard
import com.rzlabs.pricehub.ui.components.ProductPriceRow
import com.rzlabs.pricehub.ui.components.SettingsScreen
import com.rzlabs.pricehub.ui.theme.LocalSemanticColors
import com.rzlabs.pricehub.ui.theme.PriceHubTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: CatalogViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDarkTheme = when (uiState.syncSettings.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
      }

      LaunchedEffect(isDarkTheme) {
        val barStyle = if (isDarkTheme) {
          SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
          SystemBarStyle.light(
              android.graphics.Color.TRANSPARENT,
              android.graphics.Color.TRANSPARENT
          )
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
      }

      PriceHubTheme(
          themeMode = uiState.syncSettings.themeMode,
          useDynamicColor = uiState.syncSettings.useDynamicColor,
          accentPreset = uiState.syncSettings.accentPreset
      ) {
        PriceHubApp(
            uiState = uiState,
            viewModel = viewModel
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceHubApp(
    uiState: CatalogUiState,
    viewModel: CatalogViewModel
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

  var showSettingsScreen by remember { mutableStateOf(false) }
  var selectedProductForDetails by remember { mutableStateOf<ProductEntity?>(null) }
  var showEditorSheet by remember { mutableStateOf(false) }
  var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var showSortMenu by remember { mutableStateOf(false) }

  val groupsGridState = rememberLazyGridState()
  val productsGridState = rememberLazyGridState()

  val isShowingProducts = uiState.selectedGroup != null || uiState.searchQuery.isNotEmpty()
  val fabExpanded by remember(isShowingProducts) {
    derivedStateOf {
      val state = if (isShowingProducts) productsGridState else groupsGridState
      state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset < 40
    }
  }

  // Automatically sync with Google Docs whenever the app resumes in foreground on any device
  // and pause background polling when the app moves to background.
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
        Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      viewModel.onAppPaused()
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // Silent auto-sign-in check on startup using GetGoogleIdOption (single option per request)
  LaunchedEffect(Unit) {
    val existingUser = Firebase.auth.currentUser
    if (existingUser?.email != null && uiState.syncSettings.signedInEmail.isBlank()) {
      viewModel.onGoogleAccountSignedIn(existingUser.email!!)
      return@LaunchedEffect
    }
    if (existingUser == null) {
      val clientId = try {
        context.getString(R.string.default_web_client_id)
      } catch (_: Exception) {
        null
      }
      if (!clientId.isNullOrBlank()) {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        try {
          val result = credentialManager.getCredential(context, request)
          val cred = result.credential
          if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCred = GoogleIdTokenCredential.createFrom(cred.data)
            val authCred = GoogleAuthProvider.getCredential(googleIdTokenCred.idToken, null)
            Firebase.auth.signInWithCredential(authCred).await()
            val email = Firebase.auth.currentUser?.email ?: googleIdTokenCred.id
            if (email.isNotBlank()) {
              viewModel.onGoogleAccountSignedIn(email)
            }
          }
        } catch (_: Exception) {
          // Silent check only; user can sign in interactively
        }
      }
    }
  }

  BackHandler(
      enabled = showSettingsScreen || uiState.searchQuery.isNotEmpty() || uiState.selectedGroup != null
  ) {
    when {
      showSettingsScreen -> showSettingsScreen = false
      uiState.searchQuery.isNotEmpty() -> viewModel.updateSearchQuery("")
      uiState.selectedGroup != null -> viewModel.openGroup(null)
    }
  }

  // Google Identity Services AuthorizationClient launcher for Google Docs & Drive scopes
  val authIntentSenderLauncher = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartIntentSenderForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK && result.data != null) {
      try {
        val authResult = Identity.getAuthorizationClient(context)
            .getAuthorizationResultFromIntent(result.data!!)
        val token = authResult.accessToken
        if (!token.isNullOrBlank()) {
          viewModel.onOAuthAccessTokenReceived(token)
        } else {
          viewModel.onOAuthError("Signed in with Google. To push to private Docs, paste an OAuth token or use a shared Google Doc link.")
        }
      } catch (e: Exception) {
        Log.w("Auth", "OAuth resolution result error: ${e.message}", e)
        viewModel.onOAuthError("Google Docs scope error: ${e.localizedMessage ?: "Failed"}")
      }
    } else {
      Log.w("Auth", "Google Docs scope resolution returned resultCode=${result.resultCode}")
      if (uiState.syncSettings.signedInEmail.isNotBlank()) {
        viewModel.onOAuthError(
            "Signed in as ${uiState.syncSettings.signedInEmail}. You can pull any shared Google Doc link immediately."
        )
      } else {
        viewModel.onOAuthError(
            "Google authorization was cancelled. Try again or paste a shared Doc link in Settings."
        )
      }
    }
  }

  val requestDocsScopeAuthorization: (String?) -> Unit = { accountEmail ->
    try {
      val scopes = listOf(
          Scope("https://www.googleapis.com/auth/documents"),
          Scope("https://www.googleapis.com/auth/drive.metadata.readonly"),
          Scope("https://www.googleapis.com/auth/drive.file")
      )
      val builder = AuthorizationRequest.builder().setRequestedScopes(scopes)
      if (!accountEmail.isNullOrBlank() && accountEmail.contains("@")) {
        builder.setAccount(Account(accountEmail, "com.google"))
      }

      Identity.getAuthorizationClient(context)
          .authorize(builder.build())
          .addOnSuccessListener { authorizationResult ->
            if (authorizationResult.hasResolution()) {
              val pendingIntent = authorizationResult.pendingIntent
              if (pendingIntent != null) {
                authIntentSenderLauncher.launch(
                    IntentSenderRequest.Builder(pendingIntent).build()
                )
              }
            } else {
              val token = authorizationResult.accessToken
              if (!token.isNullOrBlank()) {
                viewModel.onOAuthAccessTokenReceived(token)
              }
            }
          }
          .addOnFailureListener { e ->
            Log.w("Auth", "AuthorizationClient scope request failed: ${e.message}", e)
            val statusCode = (e as? ApiException)?.statusCode
            val isConfigError = statusCode in listOf(10, 16, 28444, 12500)
            when {
              isConfigError -> {
                viewModel.onOAuthError(
                    "Google OAuth not registered for ${context.packageName} (SHA-1 mismatch). Add this app's package & SHA-1 in Google Cloud Console, or open Settings to paste a shared Doc link."
                )
              }
              !accountEmail.isNullOrBlank() -> {
                viewModel.onOAuthError(
                    "Signed in as $accountEmail. Ready to pull from shared Google Doc links."
                )
              }
              else -> {
                viewModel.onOAuthError(
                    "Could not sign in with Google (${statusCode ?: "error"}): ${e.localizedMessage ?: "Check Google Cloud OAuth setup"}"
                )
              }
            }
          }
    } catch (e: Exception) {
      Log.e("Auth", "AuthorizationClient exception", e)
      viewModel.onOAuthError("Google Sign-In unavailable: ${e.localizedMessage ?: "Error"}")
    }
  }

  // Interactive Google Sign-In via CredentialManager (GetSignInWithGoogleOption) + Docs Scope Request
  val requestGoogleDocsOAuth: () -> Unit = {
    val clientId = try {
      context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
      ""
    }

    if (clientId.isBlank()) {
      requestDocsScopeAuthorization(uiState.syncSettings.signedInEmail.takeIf { it.isNotBlank() })
    } else {
      val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
      val request = GetCredentialRequest.Builder()
          .addCredentialOption(signInOption)
          .build()

      coroutineScope.launch {
        try {
          val result = credentialManager.getCredential(context.findActivity() ?: context, request)
          val credential = result.credential
          if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCred = GoogleIdTokenCredential.createFrom(credential.data)
            val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCred.idToken, null)
            Firebase.auth.signInWithCredential(authCredential).await()
            val email = Firebase.auth.currentUser?.email ?: googleIdTokenCred.id
            viewModel.onGoogleAccountSignedIn(email)
            requestDocsScopeAuthorization(email)
          } else {
            viewModel.onOAuthError("Unexpected credential type received.")
          }
        } catch (e: GetCredentialCancellationException) {
          Log.w("Auth", "CredentialManager cancelled/dismissed (${e.message}); trying AuthorizationClient fallback", e)
          requestDocsScopeAuthorization(uiState.syncSettings.signedInEmail.takeIf { it.isNotBlank() })
        } catch (e: NoCredentialException) {
          Log.w("Auth", "CredentialManager no credential (${e.message}); trying AuthorizationClient fallback", e)
          requestDocsScopeAuthorization(uiState.syncSettings.signedInEmail.takeIf { it.isNotBlank() })
        } catch (e: Exception) {
          Log.e("Auth", "CredentialManager Google Sign-In failed: ${e.message}", e)
          requestDocsScopeAuthorization(uiState.syncSettings.signedInEmail.takeIf { it.isNotBlank() })
        }
      }
    }
  }

  val handleSyncAction: () -> Unit = {
    viewModel.syncNow(
        onNeedsSetup = {
          requestGoogleDocsOAuth()
        }
    )
  }

  LaunchedEffect(uiState.statusBannerId, uiState.statusBannerMessage) {
    val msg = uiState.statusBannerMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(
          message = msg,
          duration = if (uiState.statusBannerIsError) SnackbarDuration.Long else SnackbarDuration.Short
      )
      viewModel.dismissStatusBanner()
    }
  }

  if (showSettingsScreen) {
    SettingsScreen(
        syncSettings = uiState.syncSettings,
        isOnline = uiState.isOnline,
        isSyncing = uiState.isSyncing,
        recentDriveDocs = uiState.recentDriveDocs,
        statusBannerMessage = uiState.statusBannerMessage,
        snackbarHostState = snackbarHostState,
        statusBannerIsError = uiState.statusBannerIsError,
        onBack = { showSettingsScreen = false },
        onDismissStatusBanner = viewModel::dismissStatusBanner,
        onUpdateShopTitle = viewModel::updateShopTitle,
        onUpdateThemeMode = viewModel::updateThemeMode,
        onUpdateUseDynamicColor = viewModel::updateUseDynamicColor,
        onUpdateAccentPreset = viewModel::updateAccentPreset,
        onUpdateProfitRules = viewModel::updateProfitRules,
        onRecalculateAllPrices = viewModel::recalculateAllPrices,
        onUpdateLayoutPreferences = viewModel::updateLayoutPreferences,
        onUpdateHideBuyingInDetails = viewModel::updateHideBuyingInDetails,
        onUpdateCurrencySymbol = viewModel::setCurrencySymbol,
        onUpdateDefaultSort = viewModel::setDefaultSortOption,
        onUpdateBrandSort = viewModel::setBrandSortOption,
        onRequestGoogleOAuth = requestGoogleDocsOAuth,
        onUpdateManualToken = viewModel::onOAuthAccessTokenReceived,
        onUpdateDocUrlOrId = viewModel::updateDocUrlOrId,
        onPullFromGoogleDoc = viewModel::pullFromGoogleDoc,
        onPushToGoogleDoc = viewModel::pushToGoogleDoc,
        onCreateNewGoogleDoc = viewModel::createNewGoogleDoc,
        onListRecentDriveDocs = viewModel::listRecentDriveDocs,
        onToggleAutoSync = viewModel::setAutoSync,
        onImportCustomJson = viewModel::importCustomJson,
        onExportCatalogJson = viewModel::exportCatalogJson,
        onClearAllProducts = viewModel::clearAllProducts
    )
  } else {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
          SnackbarHost(hostState = snackbarHostState) { data ->
            val isError = uiState.statusBannerIsError
            Snackbar(
                snackbarData = data,
                containerColor = if (isError) {
                  MaterialTheme.colorScheme.errorContainer
                } else {
                  MaterialTheme.colorScheme.inverseSurface
                },
                contentColor = if (isError) {
                  MaterialTheme.colorScheme.onErrorContainer
                } else {
                  MaterialTheme.colorScheme.inverseOnSurface
                },
                actionColor = if (isError) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.inversePrimary
                }
            )
          }
        },
        topBar = {
          TopAppBar(
              title = {
                val activeGroup = uiState.selectedGroup
                if (activeGroup == null) {
                  Text(
                      text = uiState.syncSettings.shopTitle,
                      style = MaterialTheme.typography.titleLarge,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                  )
                } else {
                  Column {
                    Text(
                        text = activeGroup,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (uiState.searchQuery.isEmpty()) {
                      val count = uiState.displayedProducts.size
                      Text(
                          text = "$count ${if (count == 1) "item" else "items"}",
                          style = MaterialTheme.typography.bodySmall.copy(
                              color = MaterialTheme.colorScheme.onSurfaceVariant
                          ),
                          maxLines = 1
                      )
                    }
                  }
                }
              },
              navigationIcon = {
                if (uiState.selectedGroup != null) {
                  IconButton(
                      onClick = { viewModel.openGroup(null) },
                      modifier = Modifier.testTag("back_to_groups_button")
                  ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                  }
                }
              },
              actions = {
                SyncStatusPill(
                    isOnline = uiState.isOnline,
                    isSyncing = uiState.isSyncing,
                    hasLinkedDoc = uiState.syncSettings.googleDocId.isNotBlank() ||
                        uiState.syncSettings.oauthAccessToken.isNotBlank(),
                    hasPendingChanges = uiState.syncSettings.hasPendingLocalChanges,
                    lastSyncSuccessPulseAt = uiState.lastSyncSuccessPulseAt,
                    onClick = handleSyncAction
                )
                IconButton(
                    onClick = { showSettingsScreen = true },
                    modifier = Modifier.testTag("open_settings_button")
                ) {
                  Icon(
                      imageVector = Icons.Outlined.Settings,
                      contentDescription = "Settings"
                  )
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                  scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
              ),
              scrollBehavior = scrollBehavior
          )
        },
        floatingActionButton = {
          val fabOnClick: () -> Unit = {
            if (!uiState.isOnline) {
              viewModel.showOfflineEditBlockedMessage()
            } else {
              editingProduct = null
              showEditorSheet = true
            }
          }
          val fabLabel = when {
            !uiState.isOnline -> "Offline"
            uiState.selectedTab == CatalogTab.PHONES -> "Add phone"
            else -> "Add accessory"
          }
          ExtendedFloatingActionButton(
              onClick = fabOnClick,
              expanded = fabExpanded,
              icon = {
                Icon(
                    imageVector = if (uiState.isOnline) Icons.Default.Add else Icons.Outlined.CloudOff,
                    contentDescription = if (uiState.isOnline) fabLabel else "Offline"
                )
              },
              text = {
                Text(
                    text = fabLabel,
                    maxLines = 1,
                    softWrap = false
                )
              },
              containerColor = if (uiState.isOnline) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
              },
              contentColor = if (uiState.isOnline) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              modifier = Modifier.testTag("add_product_fab")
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
          // Search & Sort row
          Row(
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
              Row(
                  modifier = Modifier
                      .fillMaxSize()
                      .padding(start = 16.dp, end = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                  if (uiState.searchQuery.isEmpty()) {
                    Text(
                        text = if (uiState.selectedGroup != null) {
                          "Search in ${uiState.selectedGroup}"
                        } else {
                          "Search model, brand, or price"
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                  }
                  BasicTextField(
                      value = uiState.searchQuery,
                      onValueChange = viewModel::updateSearchQuery,
                      singleLine = true,
                      textStyle = MaterialTheme.typography.bodyLarge.copy(
                          color = MaterialTheme.colorScheme.onSurface
                      ),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                      keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                      modifier = Modifier
                          .fillMaxWidth()
                          .testTag("search_input")
                  )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                  IconButton(
                      onClick = { viewModel.updateSearchQuery("") },
                      modifier = Modifier.testTag("clear_search_button")
                  ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            }

            val isSortingProducts = uiState.selectedGroup != null || uiState.searchQuery.isNotEmpty()
            Box {
              FilledTonalIconButton(
                  onClick = { showSortMenu = true },
                  modifier = Modifier
                      .size(48.dp)
                      .testTag("sort_button")
              ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = if (isSortingProducts) "Sort products" else "Sort brands"
                )
              }

              DropdownMenu(
                  expanded = showSortMenu,
                  onDismissRequest = { showSortMenu = false }
              ) {
                if (isSortingProducts) {
                  SortOption.entries.forEach { option ->
                    val isCurrent = uiState.effectiveSortOption == option
                    DropdownMenuItem(
                        text = {
                          Text(
                              text = option.label,
                              fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                          )
                        },
                        leadingIcon = if (isCurrent) {
                          {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                          }
                        } else {
                          null
                        },
                        onClick = {
                          viewModel.updateSortOption(option)
                          showSortMenu = false
                        }
                    )
                  }
                } else {
                  GroupSortOption.entries.forEach { option ->
                    val isCurrent = uiState.syncSettings.brandSortOption == option
                    DropdownMenuItem(
                        text = {
                          Text(
                              text = option.label,
                              fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                          )
                        },
                        leadingIcon = if (isCurrent) {
                          {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                          }
                        } else {
                          null
                        },
                        onClick = {
                          viewModel.setBrandSortOption(option)
                          showSortMenu = false
                        }
                    )
                  }
                }
              }
            }
          }

          if (uiState.selectedGroup == null && uiState.searchQuery.isEmpty()) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
              val tabs = listOf(
                  Triple(
                      CatalogTab.PHONES,
                      "Phones (${uiState.existingPhoneBrands.size})",
                      "tab_phones"
                  ),
                  Triple(
                      CatalogTab.ACCESSORIES,
                      "Accessories (${uiState.existingAccessoryCategories.size})",
                      "tab_accessories"
                  )
              )
              tabs.forEachIndexed { index, (tab, label, tag) ->
                SegmentedButton(
                    selected = uiState.selectedTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                    modifier = Modifier.testTag(tag),
                    label = {
                      Text(
                          text = label,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                      )
                    }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          AnimatedContent(
              targetState = isShowingProducts to uiState.selectedGroup,
              transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
              label = "catalog_navigation_transition",
              modifier = Modifier.fillMaxSize()
          ) { (showingProducts, activeGroup) ->
            if (!showingProducts) {
              if (uiState.groupsWithCounts.isEmpty()) {
                EmptyStateView(
                    title = "No ${uiState.selectedTab.title.lowercase()} yet",
                    subtitle = "Sync with Google Docs to import your catalog, or add an item manually.",
                    icon = if (uiState.selectedTab == CatalogTab.PHONES) {
                      Icons.Outlined.Smartphone
                    } else {
                      Icons.Outlined.Headphones
                    },
                    onSyncClick = handleSyncAction,
                    onOpenSettings = { showSettingsScreen = true }
                )
              } else {
                LazyVerticalGrid(
                    state = groupsGridState,
                    columns = GridCells.Fixed(uiState.syncSettings.brandGridColumns),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("groups_grid")
                ) {
                  items(
                      items = uiState.groupsWithCounts,
                      key = { it.first }
                  ) { (groupName, count) ->
                    BrandOrCategoryCard(
                        groupName = groupName,
                        itemCount = count,
                        productType = uiState.selectedTab.productType,
                        columns = uiState.syncSettings.brandGridColumns,
                        onClick = { viewModel.openGroup(groupName) }
                    )
                  }
                }
              }
            } else {
              if (uiState.displayedProducts.isEmpty()) {
                EmptyStateView(
                    title = "No matching products",
                    subtitle = "Try another search term or add a new item.",
                    icon = Icons.Default.Search,
                    onSyncClick = null,
                    onOpenSettings = { showSettingsScreen = true }
                )
              } else {
                val productColumns = uiState.syncSettings.productGridColumns
                LazyVerticalGrid(
                    state = productsGridState,
                    columns = GridCells.Fixed(productColumns),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("products_grid")
                ) {
                  items(
                      items = uiState.displayedProducts,
                      key = { it.id }
                  ) { product ->
                    if (productColumns >= 2) {
                      ProductPriceGridCard(
                          product = product,
                          currencySymbol = uiState.syncSettings.currencySymbol,
                          showGroupSubtitle = activeGroup == null,
                          onClick = { selectedProductForDetails = product }
                      )
                    } else {
                      ProductPriceRow(
                          product = product,
                          currencySymbol = uiState.syncSettings.currencySymbol,
                          showGroupSubtitle = activeGroup == null,
                          onClick = { selectedProductForDetails = product }
                      )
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

  selectedProductForDetails?.let { detailProduct ->
    val latestProduct = uiState.allProducts.find { it.id == detailProduct.id } ?: detailProduct
    ProductDetailsSheet(
        product = latestProduct,
        currencySymbol = uiState.syncSettings.currencySymbol,
        hideBuyingCostByDefault = uiState.syncSettings.hideBuyingCostInDetails,
        isOnline = uiState.isOnline,
        onDismiss = { selectedProductForDetails = null },
        onEditClick = {
          if (!uiState.isOnline) {
            viewModel.showOfflineEditBlockedMessage()
          } else {
            editingProduct = latestProduct
            selectedProductForDetails = null
            showEditorSheet = true
          }
        },
        onDeleteClick = {
          if (!uiState.isOnline) {
            viewModel.showOfflineEditBlockedMessage()
          } else {
            viewModel.deleteProduct(
                id = latestProduct.id,
                onNeedsAuth = requestGoogleDocsOAuth
            )
            selectedProductForDetails = null
          }
        }
    )
  }

  if (showEditorSheet) {
    ProductEditorSheet(
        initialProduct = editingProduct,
        defaultProductType = uiState.selectedTab.productType,
        prefilledGroupName = uiState.selectedGroup,
        existingPhoneBrands = uiState.existingPhoneBrands,
        existingAccessoryCategories = uiState.existingAccessoryCategories,
        phoneMarginPercent = uiState.syncSettings.phoneMarginPercent,
        accessoryMarginPercent = uiState.syncSettings.accessoryMarginPercent,
        roundingRule = uiState.syncSettings.roundingRule,
        currencySymbol = uiState.syncSettings.currencySymbol,
        isOnline = uiState.isOnline,
        onDismiss = {
          showEditorSheet = false
          editingProduct = null
        },
        onSave = { updatedProduct ->
          viewModel.saveProduct(
              product = updatedProduct,
              onNeedsAuth = requestGoogleDocsOAuth
          )
        }
    )
  }
}

private enum class SyncPillVisualState {
  OFFLINE,
  SYNCING,
  JUST_SYNCED,
  PENDING_PUSH,
  IDLE
}

@Composable
private fun SyncStatusPill(
    isOnline: Boolean,
    isSyncing: Boolean,
    hasLinkedDoc: Boolean,
    hasPendingChanges: Boolean,
    lastSyncSuccessPulseAt: Long,
    onClick: () -> Unit
) {
  val semantic = LocalSemanticColors.current

  var showRecentSyncedPulse by remember { mutableStateOf(false) }
  LaunchedEffect(lastSyncSuccessPulseAt) {
    if (lastSyncSuccessPulseAt > 0L) {
      showRecentSyncedPulse = true
      delay(2_500L)
      showRecentSyncedPulse = false
    }
  }

  val syncState = when {
    !isOnline -> SyncPillVisualState.OFFLINE
    isSyncing -> SyncPillVisualState.SYNCING
    showRecentSyncedPulse -> SyncPillVisualState.JUST_SYNCED
    hasPendingChanges && hasLinkedDoc -> SyncPillVisualState.PENDING_PUSH
    else -> SyncPillVisualState.IDLE
  }

  val containerColor by animateColorAsState(
      targetValue = when (syncState) {
        SyncPillVisualState.OFFLINE -> MaterialTheme.colorScheme.errorContainer
        SyncPillVisualState.SYNCING -> MaterialTheme.colorScheme.primaryContainer
        SyncPillVisualState.JUST_SYNCED -> semantic.positiveContainer
        SyncPillVisualState.PENDING_PUSH -> semantic.warningContainer
        SyncPillVisualState.IDLE -> MaterialTheme.colorScheme.surfaceContainerHigh
      },
      animationSpec = tween(200),
      label = "sync_container_color"
  )

  val contentColor by animateColorAsState(
      targetValue = when (syncState) {
        SyncPillVisualState.OFFLINE -> MaterialTheme.colorScheme.onErrorContainer
        SyncPillVisualState.SYNCING -> MaterialTheme.colorScheme.onPrimaryContainer
        SyncPillVisualState.JUST_SYNCED -> semantic.onPositiveContainer
        SyncPillVisualState.PENDING_PUSH -> semantic.onWarningContainer
        SyncPillVisualState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
      },
      animationSpec = tween(200),
      label = "sync_content_color"
  )

  Surface(
      onClick = onClick,
      shape = CircleShape,
      color = containerColor,
      contentColor = contentColor,
      modifier = Modifier
          .height(36.dp)
          .animateContentSize()
          .testTag("top_sync_button")
  ) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      when (syncState) {
        SyncPillVisualState.SYNCING -> {
          CircularProgressIndicator(
              modifier = Modifier.size(14.dp),
              strokeWidth = 2.dp,
              color = contentColor
          )
        }
        SyncPillVisualState.OFFLINE -> {
          Icon(
              imageVector = Icons.Outlined.CloudOff,
              contentDescription = "Offline",
              modifier = Modifier.size(16.dp)
          )
        }
        SyncPillVisualState.JUST_SYNCED -> {
          Icon(
              imageVector = Icons.Default.Check,
              contentDescription = "Synced",
              modifier = Modifier.size(16.dp)
          )
        }
        SyncPillVisualState.PENDING_PUSH -> {
          Icon(
              imageVector = Icons.Outlined.CloudUpload,
              contentDescription = "Push pending changes",
              modifier = Modifier.size(16.dp)
          )
        }
        SyncPillVisualState.IDLE -> {
          Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = "Sync with Google Docs",
              tint = if (hasLinkedDoc) semantic.positive else contentColor,
              modifier = Modifier.size(16.dp)
          )
        }
      }
      Text(
          text = when (syncState) {
            SyncPillVisualState.OFFLINE -> "Offline"
            SyncPillVisualState.SYNCING -> "Syncing"
            SyncPillVisualState.JUST_SYNCED -> "Synced"
            SyncPillVisualState.PENDING_PUSH -> "Push"
            SyncPillVisualState.IDLE -> "Sync"
          },
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          softWrap = false
      )
    }
  }
}

@Composable
private fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onSyncClick: (() -> Unit)?,
    onOpenSettings: () -> Unit
) {
  Box(
      modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 32.dp, vertical = 24.dp),
      contentAlignment = Alignment.Center
  ) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 360.dp)
    ) {
      Box(
          modifier = Modifier
              .size(56.dp)
              .background(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = CircleShape
              ),
          contentAlignment = Alignment.Center
      ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(28.dp)
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
          text = title,
          style = MaterialTheme.typography.titleLarge.copy(
              color = MaterialTheme.colorScheme.onSurface
          ),
          textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
          ),
          textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(24.dp))
      if (onSyncClick != null) {
        Button(
            onClick = onSyncClick,
            modifier = Modifier.fillMaxWidth()
        ) {
          Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sync Google Docs")
        }
        Spacer(modifier = Modifier.height(8.dp))
      }
      OutlinedButton(
          onClick = onOpenSettings,
          modifier = Modifier.fillMaxWidth()
      ) {
        Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Open settings")
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
