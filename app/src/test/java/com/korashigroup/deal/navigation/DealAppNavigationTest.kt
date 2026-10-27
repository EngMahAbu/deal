package com.korashigroup.deal.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// A phone-sized screen; the default Robolectric screen is so short the bottom bar covers placeholder buttons.
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class DealAppNavigationTest {
    @get:Rule val rule = createComposeRule()

    private fun text(@StringRes id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun tab(destination: TopLevelDestination): SemanticsNodeInteraction =
        rule.onNode(isSelectable() and hasText(text(destination.label)))

    private fun setContent(restoration: StateRestorationTester? = null) {
        val content: @Composable () -> Unit = { DealTheme { DealApp() } }
        if (restoration != null) restoration.setContent(content) else rule.setContent(content)
    }

    @Test
    fun `starts on Home with Home selected`() {
        setContent()

        tab(TopLevelDestination.Home).assertIsSelected()
        tab(TopLevelDestination.Buy).assertIsNotSelected()
    }

    @Test
    fun `tapping each tab selects it and shows its screen`() {
        setContent()

        TopLevelDestination.entries.forEach { destination ->
            tab(destination).performClick()

            tab(destination).assertIsSelected()
            // Top bar title, placeholder title and the tab label.
            rule.onAllNodesWithText(text(destination.label)).assertCountEquals(3)
        }
    }

    @Test
    fun `detail screen hides the bottom bar and back returns to the tab`() {
        setContent()

        rule.onNode(hasText(text(R.string.screen_unit_detail)) and hasClickAction()).performClick()
        rule.onAllNodesWithText(text(R.string.tab_home)).assertCountEquals(0)

        rule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        tab(TopLevelDestination.Home).assertIsSelected()
    }

    @Test
    fun `selected tab and its back stack survive recreation`() {
        val restoration = StateRestorationTester(rule)
        setContent(restoration)
        tab(TopLevelDestination.Sell).performClick()
        rule.onNode(hasText(text(R.string.screen_sell_request)) and hasClickAction()).performClick()

        rule.onAllNodesWithText(text(R.string.screen_sell_request)).assertCountEquals(2)

        restoration.emulateSavedInstanceStateRestore()

        // Still on the screen opened from Sell; back lands on Sell, not Home.
        rule.onAllNodesWithText(text(R.string.screen_sell_request)).assertCountEquals(2)
        rule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        tab(TopLevelDestination.Sell).assertIsSelected()
    }

    @Test
    fun `header and support buttons show on tabs only`() {
        setContent()
        rule.onNodeWithContentDescription(text(R.string.header_menu)).assertIsDisplayed()
        rule.onNodeWithContentDescription(text(R.string.support_whatsapp)).assertIsDisplayed()

        rule.onNode(hasText(text(R.string.screen_unit_detail)) and hasClickAction()).performClick()

        rule.onAllNodesWithContentDescription(text(R.string.header_menu)).assertCountEquals(0)
        rule.onAllNodesWithContentDescription(text(R.string.support_whatsapp)).assertCountEquals(0)
    }

    @Test
    fun `header opens notifications, menu and the account tab`() {
        setContent()

        rule.onNodeWithContentDescription(text(R.string.header_notifications)).performClick()
        rule.onAllNodesWithText(text(R.string.screen_notifications)).assertCountEquals(2)
        rule.onNodeWithContentDescription(text(R.string.action_back)).performClick()

        rule.onNodeWithContentDescription(text(R.string.header_menu)).performClick()
        rule.onNode(hasText(text(R.string.screen_offers)) and hasClickAction()).performClick()
        rule.onAllNodesWithText(text(R.string.screen_offers)).assertCountEquals(2)
        rule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        rule.onNodeWithContentDescription(text(R.string.action_back)).performClick()

        rule.onNodeWithContentDescription(text(R.string.header_account)).performClick()
        tab(TopLevelDestination.Account).assertIsSelected()
    }

    @Test
    fun `support button shows the call dialog and cancel closes it`() {
        setContent()

        rule.onNodeWithContentDescription(text(R.string.support_call)).performClick()
        rule.onNodeWithText(text(R.string.support_dialog_title)).assertIsDisplayed()

        rule.onNodeWithText(text(R.string.action_cancel)).performClick()
        rule.onAllNodesWithText(text(R.string.support_dialog_title)).assertCountEquals(0)
    }
}
