package dev.aina.app

import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreviewTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun shadeFollowsTheSampleAndResetsAfterRecreation() {
        ui.onNodeWithTag("ivory").performClick()
        ui.onNodeWithTag("color-SAGE").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithTag("navy").performClick()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("navy").assertIsSelected()
        ui.onNodeWithTag("color-SAGE").assertIsSelected()
        ui.onNodeWithTag("sample-color").performScrollTo().performClick()
        ui.onNodeWithTag("color-SAGE").assertIsNotSelected()
    }

    @Test fun sharedStoreLinkCanBeSavedEditedFilteredAndRemoved() {
        val title = "Blue raincoat " + System.nanoTime()
        val ctx = ui.activity
        ctx.startActivity(Intent(ctx, MainActivity::class.java).apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Raincoat https://shop.example/${System.nanoTime()}?utm_source=x")
        })
        ui.waitUntil(20000) { ui.onAllNodesWithTag("piece-name").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
        ui.onNodeWithTag("piece-name").performTextInput(title)
        ui.onNodeWithTag("wish").assertIsSelected()
        ui.onNodeWithTag("piece-save").performScrollTo().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithText(title).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
        ui.onNodeWithTag("piece-search").performTextInput("Unknown item")
        ui.onNodeWithText(title).assertDoesNotExist()
        ui.onNodeWithTag("piece-search").performTextClearance()
        ui.onNodeWithText(title).performScrollTo().performClick()
        ui.onNodeWithTag("owned").performScrollTo().performClick()
        ui.onNodeWithTag("piece-save").performScrollTo().performClick()
        ui.waitUntil(10000) { ui.onAllNodesWithTag("piece-search").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
        ui.onNodeWithText(title).performScrollTo().performClick()
        ui.onNodeWithTag("owned").assertIsSelected()
        ui.onNodeWithTag("piece-remove").performScrollTo().performClick()
        ui.onNodeWithTag("confirm-piece").performClick()
        ui.waitUntil(10000) {
            ui.onAllNodesWithTag("add-item").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
        ui.onNodeWithText(title).assertDoesNotExist()
    }

    @Test fun aCategorySuggestionIsOptionalAndCanBeOverridden() {
        ui.onNodeWithTag("manual").performClick()
        ui.onNodeWithTag("piece-name").performTextInput("Canvas sneakers")
        ui.onNodeWithTag("hint-category").performScrollTo().assertIsNotSelected().performClick()
        ui.onNodeWithTag("category-SHOES").assertIsSelected()
        ui.onNodeWithTag("category-ACCESSORY").performScrollTo().performClick()
        ui.onNodeWithTag("hint-category").assertIsNotSelected()
        ui.onNodeWithTag("cancel").performScrollTo().performClick()
    }

    @Test fun aSharedGarmentStartsInTheSuggestedCategoryAndHonorsCorrections() {
        val ctx = ui.activity
        ctx.startActivity(Intent(ctx, MainActivity::class.java).apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "https://www.musinsa.com/products/3765644")
            putExtra(Intent.EXTRA_SUBJECT, "와이드 데님 팬츠 [라이트 인디고]")
        })
        ui.waitUntil(20000) { ui.onAllNodesWithTag("product-source")
            .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
        ui.onNodeWithTag("category-BOTTOM").performScrollTo().assertIsSelected()
        ui.onNodeWithTag("category-OUTER").performScrollTo().performClick()
        ui.onNodeWithTag("piece-name").performScrollTo().performTextReplacement("Cotton shirt")
        ui.onNodeWithTag("category-OUTER").performScrollTo().assertIsSelected()
    }

    @Test fun incomingShareWaitsForPermissionToReplaceAnOpenItem() {
        ui.onNodeWithTag("manual").performClick()
        ui.onNodeWithTag("piece-name").performTextInput("Unfinished jacket")
        fun share() {
            val activity = ui.activity
            activity.startActivity(Intent(activity, MainActivity::class.java).apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "https://shop.example/coat")
            })
            ui.waitUntil(10000) {
                ui.onAllNodesWithTag("keep-editing").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
            }
        }
        share()
        ui.onNodeWithTag("keep-editing").performClick()
        ui.onNodeWithTag("piece-name").assertTextContains("Unfinished jacket")
        share()
        ui.onNodeWithTag("replace-draft").performClick()
        ui.onNodeWithTag("piece-link").assertTextContains("https://shop.example/coat")
        ui.onNodeWithText("Unfinished jacket").assertDoesNotExist()
        ui.onNodeWithTag("cancel").performClick()
    }

    @Test fun warmShareCanCancelAndPreview() {
        val ctx = ui.activity
        fun share() {
            ctx.startActivity(Intent(ctx, MainActivity::class.java).apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "See https://demo.aina.invalid/products/top-002")
            })
            ui.waitUntil(10000) { ui.onAllNodesWithTag("preview").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
        }
        share()
        ui.onNodeWithTag("cancel").performClick()
        ui.onNodeWithTag("preview").assertDoesNotExist()
        share()
        ui.onNodeWithTag("preview").performClick()
        ui.onNodeWithTag("navy").assertIsSelected()
        ui.onNodeWithTag("ivory").performClick().assertIsSelected()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("ivory").assertIsSelected()
    }
}
