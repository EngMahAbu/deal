package com.korashigroup.deal.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.korashigroup.deal.HiltTestActivity
import com.korashigroup.deal.R
import com.korashigroup.deal.core.data.session.SessionRepository
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.User
import com.korashigroup.deal.core.testing.FakeSessionRepository
import com.korashigroup.deal.feature.home.ui.HOME_BUY_LIST_TAG
import com.korashigroup.deal.feature.home.ui.HOME_SELL_LIST_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import javax.inject.Inject
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
// A phone-sized screen; the default Robolectric screen is so short the bottom bar covers placeholder buttons.
@Config(sdk = [35], qualifiers = "w360dp-h800dp", application = HiltTestApplication::class)
class DealAppNavigationTest {
    // Home reads units through Hilt; FakeDataModule serves fixtures instead of the API.
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<HiltTestActivity>()

    // The same singleton the app reads, so a test can sign in before showing the app.
    @Inject
    lateinit var sessionRepository: SessionRepository

    private fun text(@StringRes id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun tab(destination: TopLevelDestination): SemanticsNodeInteraction =
        // Only the bottom bar: in English, Home's top tab "Buy" has the same label as the Buy tab.
        rule.onNode(
            isSelectable() and hasText(text(destination.label)) and
                hasAnyAncestor(hasTestTag(BOTTOM_BAR_TAG))
        )

    private fun scrollHomeTo(@StringRes id: Int) {
        rule.onNodeWithTag(HOME_BUY_LIST_TAG).performScrollToNode(hasText(text(id)))
    }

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

            if (destination.requiresSignIn) {
                // Signed out in tests (FakeSessionRepository): the tab opens sign-in instead, and closing it stays put.
                rule.onNodeWithText(text(R.string.login_forgot_password)).assertIsDisplayed()
                rule.onNodeWithContentDescription(text(R.string.action_close)).performClick()
                tab(destination).assertIsNotSelected()
                return@forEach
            }
            tab(destination).assertIsSelected()
            when (destination) {
                // The real Home screen: its own top tabs instead of a placeholder title.
                TopLevelDestination.Home -> rule.onNode(
                    isSelectable() and hasText(text(R.string.home_tab_buy)) and
                        !hasAnyAncestor(hasTestTag(BOTTOM_BAR_TAG))
                ).assertIsSelected()

                // Needs sign-in, handled above; the signed-in Buy screen is checked from Home's closing card.
                TopLevelDestination.Buy -> Unit

                // The real Sell screen.
                TopLevelDestination.Sell -> rule.onNodeWithText(
                    text(R.string.sell_title)
                ).assertIsDisplayed()

                // The real Account screen, signed out in tests (FakeSessionRepository).
                TopLevelDestination.Account -> rule.onNodeWithText(
                    text(R.string.account_signed_out_title)
                ).assertIsDisplayed()

                // The real Swap screen.
                TopLevelDestination.Swap -> rule.onNodeWithText(
                    text(R.string.swap_title)
                ).assertIsDisplayed()
            }
        }
    }

    @Test
    fun `detail screen hides the bottom bar and back returns to the tab`() {
        setContent()
        tab(TopLevelDestination.Swap).performClick()

        rule.onNodeWithContentDescription(text(R.string.header_notifications)).performClick()
        rule.onAllNodesWithText(text(R.string.tab_home)).assertCountEquals(0)

        rule.onNodeWithText(text(R.string.action_close)).performClick()
        tab(TopLevelDestination.Swap).assertIsSelected()
    }

    @Test
    fun `signed in, home closing card opens Buy, Buy opens Sell, rules open their screen`() {
        hiltRule.inject()
        (sessionRepository as FakeSessionRepository).user.value = User(
            id = "1",
            fullName = "Test",
            phone = "01000000000",
            email = null,
            roleCode = 1,
            isPhoneVerified = true,
            avatarUrl = null
        )
        setContent()

        scrollHomeTo(R.string.home_buy_cta_button)
        rule.onNode(hasText(text(R.string.home_buy_cta_button)) and hasClickAction()).performClick()
        tab(TopLevelDestination.Buy).assertIsSelected()
        rule.onNodeWithText(
            RuntimeEnvironment.getApplication().getString(R.string.buy_count, "55"),
            substring = true
        )
            .assertExists()
        rule.onNode(hasText(text(R.string.buy_have_unit)) and hasClickAction()).performClick()
        tab(TopLevelDestination.Sell).assertIsSelected()

        // Home > Buy has no rules buttons any more (website, 2026-11-09); Home > Sell keeps them.
        tab(TopLevelDestination.Home).performClick()
        rule.onNode(
            isSelectable() and hasText(text(R.string.home_tab_sell)) and
                !hasAnyAncestor(hasTestTag(BOTTOM_BAR_TAG))
        ).performClick()
        rule.onNodeWithTag(HOME_SELL_LIST_TAG)
            .performScrollToNode(hasText(text(R.string.home_seller_rules)))
        rule.onNode(hasText(text(R.string.home_seller_rules)) and hasClickAction()).performClick()
        // The page title shows in its top bar and as its heading.
        rule.onAllNodesWithText(text(R.string.protection_title)).assertCountEquals(2)
    }

    @Test
    fun `selected tab and its back stack survive recreation`() {
        val restoration = StateRestorationTester(rule)
        setContent(restoration)
        tab(TopLevelDestination.Swap).performClick()
        rule.onNodeWithContentDescription(text(R.string.header_notifications)).performClick()

        rule.onNodeWithText(text(R.string.notifications_signed_out_title)).assertIsDisplayed()

        restoration.emulateSavedInstanceStateRestore()

        // Still on the screen opened from Swap; back lands on Swap, not Home.
        rule.onNodeWithText(text(R.string.notifications_signed_out_title)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.action_close)).performClick()
        tab(TopLevelDestination.Swap).assertIsSelected()
    }

    @Test
    fun `header and support buttons show on tabs only`() {
        setContent()
        rule.onNodeWithContentDescription(text(R.string.header_menu)).assertIsDisplayed()
        rule.onNodeWithContentDescription(text(R.string.support_whatsapp)).assertIsDisplayed()

        tab(TopLevelDestination.Swap).performClick()
        rule.onNodeWithContentDescription(text(R.string.header_notifications)).performClick()

        rule.onAllNodesWithContentDescription(text(R.string.header_menu)).assertCountEquals(0)
        rule.onAllNodesWithContentDescription(text(R.string.support_whatsapp)).assertCountEquals(0)
    }

    @Test
    fun `header opens notifications, menu and sign-in`() {
        setContent()

        rule.onNodeWithContentDescription(text(R.string.header_notifications)).performClick()
        rule.onNodeWithText(text(R.string.notifications_signed_out_title)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.action_close)).performClick()

        rule.onNodeWithContentDescription(text(R.string.header_menu)).performClick()
        rule.onNode(hasText(text(R.string.protection_title)) and hasClickAction()).performClick()
        rule.onAllNodesWithText(text(R.string.protection_title)).assertCountEquals(2)
        // The drawer closed when the row opened, so Close goes straight back to Home.
        rule.onNodeWithText(text(R.string.action_close)).performClick()
        rule.onNodeWithContentDescription(text(R.string.header_menu)).assertIsDisplayed()

        // Signed out (FakeSessionRepository), the account button is the sign-in button.
        rule.onNodeWithContentDescription(text(R.string.header_sign_in)).performClick()
        rule.onNodeWithText(text(R.string.login_forgot_password)).assertIsDisplayed()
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
