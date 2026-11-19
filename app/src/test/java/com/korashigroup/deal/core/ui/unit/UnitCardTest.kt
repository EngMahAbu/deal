package com.korashigroup.deal.core.ui.unit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.model.UnitListing
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-w400dp-h900dp")
class UnitCardTest {
    @get:Rule val rule = createComposeRule()

    private var clicks = 0
    private var favouriteClicks = 0

    private fun show(unit: UnitListing, inBudget: Boolean = false, withFavourite: Boolean = false) {
        rule.setContent {
            DealTheme {
                UnitCard(
                    unit = unit,
                    onClick = { clicks++ },
                    inBudget = inBudget,
                    onFavouriteClick = if (withFavourite) ({ favouriteClicks++ }) else null
                )
            }
        }
    }

    @Test
    fun `discounted unit shows the website's figures and badges`() {
        show(previewUnit, inBudget = true)

        rule.onNodeWithText("150K EGP off").assertIsDisplayed()
        rule.onAllNodesWithText("Negotiable").assertCountEquals(0)
        rule.onNodeWithText("Verified").assertIsDisplayed()
        rule.onNodeWithText("In budget").assertIsDisplayed()
        rule.onNodeWithText("Palm Hills New Cairo").assertIsDisplayed()
        rule.onNodeWithText(
            "Fifth Settlement, New Cairo · Palm Hills Developments"
        ).assertIsDisplayed()
        rule.onNodeWithText("EGP 1,700,000").assertIsDisplayed()
        rule.onNodeWithText("EGP 1,850,000").assertIsDisplayed()
        rule.onNodeWithText("Apartment").assertIsDisplayed()
        rule.onNodeWithText("3 beds").assertIsDisplayed()
        rule.onNodeWithText("175 m²").assertIsDisplayed()
        rule.onNodeWithText("About 4.39M EGP below market").assertIsDisplayed()
    }

    @Test
    fun `plain unit hides the optional badges and the old price`() {
        show(previewUnitPlain)

        rule.onNodeWithText("EGP 1,850,000").assertIsDisplayed()
        listOf("150K EGP off", "Negotiable", "Verified", "In budget").forEach {
            rule.onAllNodesWithText(it).assertCountEquals(0)
        }
        rule.onAllNodesWithContentDescription("Save").assertCountEquals(0)
    }

    @Test
    fun `card, more details and heart report their clicks`() {
        show(previewUnit, withFavourite = true)

        rule.onNodeWithText("More details").performClick()
        rule.onNodeWithContentDescription("Save").performClick()

        assertEquals(1, clicks)
        assertEquals(1, favouriteClicks)
    }

    @Test
    fun `compare button shows add and in compare states and handles clicks`() {
        var compareClicks = 0
        var isCompared by androidx.compose.runtime.mutableStateOf(false)
        rule.setContent {
            DealTheme {
                UnitCard(
                    unit = previewUnit,
                    onClick = { clicks++ },
                    onCompareClick = { compareClicks++ },
                    isCompared = isCompared
                )
            }
        }

        rule.onNodeWithText("Add to compare").assertIsDisplayed().performClick()
        assertEquals(1, compareClicks)
        assertEquals(0, clicks)

        isCompared = true
        rule.onNodeWithText("In compare").assertIsDisplayed()
    }
}
