package com.rzlabs.pricehub

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.rzlabs.pricehub.data.SyncSettings
import com.rzlabs.pricehub.model.ProductEntity
import com.rzlabs.pricehub.model.ProductType
import com.rzlabs.pricehub.ui.components.BrandOrCategoryCard
import com.rzlabs.pricehub.ui.components.ProductDetailsSheet
import com.rzlabs.pricehub.ui.components.ProductPriceRow
import com.rzlabs.pricehub.ui.components.SettingsScreen
import com.rzlabs.pricehub.ui.theme.PriceHubTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PriceHubUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun brandOrCategoryCard_displaysNameCountAndHandlesClick() {
    var clicked = false
    composeTestRule.setContent {
      PriceHubTheme(useDynamicColor = false) {
        BrandOrCategoryCard(
            groupName = "Samsung",
            itemCount = 4,
            productType = ProductType.PHONE,
            columns = 2,
            onClick = { clicked = true }
        )
      }
    }

    composeTestRule.onNodeWithText("Samsung").assertIsDisplayed()
    composeTestRule.onNodeWithText("4 models").assertIsDisplayed()
    composeTestRule.onNodeWithText("SA").assertIsDisplayed()
    composeTestRule.onNodeWithTag("group_card_samsung").performClick()
    assertTrue(clicked)
  }

  @Test
  fun productPriceRow_displaysTitleAndFormattedPrice() {
    val product = ProductEntity(
        id = "phone_samsung_a15",
        type = ProductType.PHONE.key,
        groupName = "Samsung",
        title = "Galaxy A15",
        buyingPrice = 12000,
        sellingPrice = 13200
    )

    composeTestRule.setContent {
      PriceHubTheme(useDynamicColor = false) {
        ProductPriceRow(
            product = product,
            currencySymbol = "৳",
            showGroupSubtitle = true,
            onClick = {}
        )
      }
    }

    composeTestRule.onNodeWithText("Galaxy A15").assertIsDisplayed()
    composeTestRule.onNodeWithText("Samsung").assertIsDisplayed()
    composeTestRule.onNodeWithTag("selling_price_phone_samsung_a15", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("৳13,200").assertIsDisplayed()
  }

  @Test
  fun productDetailsSheet_hidesBuyingCostByDefaultAndRevealsOnTap() {
    val product = ProductEntity(
        id = "phone_nokia_105",
        type = ProductType.PHONE.key,
        groupName = "Nokia",
        title = "Nokia 105",
        buyingPrice = 1000,
        sellingPrice = 1100
    )

    composeTestRule.setContent {
      PriceHubTheme(useDynamicColor = false) {
        ProductDetailsSheet(
            product = product,
            currencySymbol = "৳",
            hideBuyingCostByDefault = true,
            isOnline = true,
            onDismiss = {},
            onEditClick = {},
            onDeleteClick = {}
        )
      }
    }

    composeTestRule.onNodeWithText("Reveal").assertIsDisplayed()
    composeTestRule.onNodeWithText("৳1,000").assertDoesNotExist()

    composeTestRule.onNodeWithTag("details_cost_card").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Hide").assertIsDisplayed()
    composeTestRule.onNodeWithText("৳1,000").assertIsDisplayed()
  }

  @Test
  fun settingsScreen_rendersCleanMaterial3SectionsWithoutRemovedSlopLabels() {
    var backClicks = 0
    composeTestRule.setContent {
      PriceHubTheme(useDynamicColor = false) {
        SettingsScreen(
            syncSettings = SyncSettings(),
            isOnline = true,
            isSyncing = false,
            recentDriveDocs = emptyList(),
            statusBannerMessage = null,
            onBack = { backClicks++ },
            onDismissStatusBanner = {},
            onUpdateShopTitle = {},
            onUpdateThemeMode = {},
            onUpdateUseDynamicColor = {},
            onUpdateAccentPreset = {},
            onUpdateProfitRules = { _, _, _ -> },
            onRecalculateAllPrices = { _, _, _ -> },
            onUpdateLayoutPreferences = { _, _ -> },
            onUpdateHideBuyingInDetails = {},
            onUpdateCurrencySymbol = {},
            onUpdateDefaultSort = {},
            onUpdateBrandSort = {},
            onRequestGoogleOAuth = {},
            onUpdateManualToken = {},
            onUpdateDocUrlOrId = {},
            onPullFromGoogleDoc = {},
            onPushToGoogleDoc = {},
            onCreateNewGoogleDoc = {},
            onListRecentDriveDocs = {},
            onToggleAutoSync = {},
            onImportCustomJson = {},
            onExportCatalogJson = {},
            onClearAllProducts = {}
        )
      }
    }

    composeTestRule.onNodeWithText("Appearance").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pricing rules").assertExists()
    composeTestRule.onNodeWithText("Shop & display").assertExists()
    composeTestRule.onNodeWithText("Google Docs sync & data").assertExists()
    composeTestRule.onNodeWithText("Liquid Glass").assertDoesNotExist()
    composeTestRule.onNodeWithText("Aurora Mesh Glow").assertDoesNotExist()

    composeTestRule.onNodeWithTag("settings_back_button").performClick()
    assertEquals(1, backClicks)
  }
}
