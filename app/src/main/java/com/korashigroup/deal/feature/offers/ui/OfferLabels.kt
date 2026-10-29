package com.korashigroup.deal.feature.offers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.korashigroup.deal.R
import com.korashigroup.deal.core.designsystem.theme.DealSpacing
import com.korashigroup.deal.core.designsystem.theme.DealTheme
import com.korashigroup.deal.core.util.formatNumber
import com.korashigroup.deal.feature.offers.domain.OfferActor
import com.korashigroup.deal.feature.offers.domain.OfferMove
import com.korashigroup.deal.feature.offers.domain.OfferMoveType
import com.korashigroup.deal.feature.offers.domain.OfferStatus
import com.korashigroup.deal.feature.offers.domain.OfferThread
import java.time.Duration
import java.time.Instant

private const val MINUTES_PER_HOUR = 60L

/** The website's four badge tones: your turn, waiting, agreed, closed. */
enum class OfferTone { Turn, Wait, Good, Off }

@Composable
fun price(amount: Long): String = stringResource(R.string.price_egp, formatNumber(amount))

/** "مشتري 1" in Arabic, "Buyer 1" in English, as the website renames the server's Arabic label. */
@Composable
fun OfferThread.buyerName(): String =
    buyerLabel.replace("مشتري", stringResource(R.string.offers_buyer_word))

/** The website's `e0`. */
@Composable
fun OfferThread.statusLabel(): Pair<String, OfferTone> = when (status) {
    OfferStatus.AWAITING_SELLER, OfferStatus.AWAITING_BUYER -> when {
        isYourTurn -> stringResource(R.string.offers_status_your_turn) to OfferTone.Turn
        isBuyer -> stringResource(R.string.offers_status_waiting_owner) to OfferTone.Wait
        else -> stringResource(R.string.offers_status_waiting_buyer, buyerName()) to OfferTone.Wait
    }

    OfferStatus.AGREED -> stringResource(R.string.offers_status_agreed) to OfferTone.Good

    OfferStatus.REJECTED -> stringResource(R.string.offers_status_rejected) to OfferTone.Off

    OfferStatus.WITHDRAWN -> stringResource(R.string.offers_status_withdrawn) to OfferTone.Off

    OfferStatus.EXPIRED -> stringResource(R.string.offers_status_expired) to OfferTone.Off

    OfferStatus.UNKNOWN -> stringResource(R.string.offers_status_closed) to OfferTone.Off
}

/** The website's `t0`: time left to answer, only while the offer is open. */
@Composable
fun OfferThread.countdown(now: Instant): String? {
    val deadline = deadlineAt?.takeIf { isOpen } ?: return null
    val left = Duration.between(now, deadline)
    return when {
        left.isNegative || left.isZero -> stringResource(R.string.offers_time_up)

        left.toHours() >= 1 -> stringResource(R.string.offers_hours_left, left.toHours().toString())

        else -> stringResource(
            R.string.offers_minutes_left,
            left.toMinutes().coerceIn(1, MINUTES_PER_HOUR).toString()
        )
    }
}

/** Where a move sits in the history: the user's own, the other side's, or a system line. */
enum class MoveSide { Mine, Theirs, System }

fun OfferMove.side(thread: OfferThread): MoveSide = when (actor) {
    OfferActor.BUYER -> if (thread.isBuyer) MoveSide.Mine else MoveSide.Theirs
    OfferActor.SELLER -> if (thread.isBuyer) MoveSide.Theirs else MoveSide.Mine
    else -> MoveSide.System
}

/** The website's `tg`: "You: offer", "Owner: countered with", … */
@Composable
fun OfferMove.label(thread: OfferThread, first: Boolean): String {
    val who = when {
        side(thread) == MoveSide.Mine -> stringResource(R.string.offers_you)
        actor == OfferActor.BUYER -> thread.buyerName()
        else -> stringResource(R.string.offers_owner)
    }
    return when (type) {
        OfferMoveType.OFFER -> stringResource(
            if (first) R.string.offers_move_offer else R.string.offers_move_raise,
            who
        )

        OfferMoveType.COUNTER -> stringResource(R.string.offers_move_counter, who)

        OfferMoveType.ACCEPT -> stringResource(R.string.offers_move_accept, who)

        OfferMoveType.REJECT -> stringResource(R.string.offers_move_reject, who)

        OfferMoveType.WITHDRAW -> stringResource(R.string.offers_move_withdraw, who)

        OfferMoveType.EXPIRE -> note ?: stringResource(R.string.offers_move_expire)

        OfferMoveType.UNKNOWN -> note ?: stringResource(R.string.offers_move_closed)
    }
}

@Composable
fun StatusPill(text: String, tone: OfferTone, modifier: Modifier = Modifier) {
    val colors = DealTheme.colors
    val (background: Color, content: Color) = when (tone) {
        OfferTone.Turn -> colors.accentSoft to colors.accentInk
        OfferTone.Wait -> colors.brandSoft to colors.brand
        OfferTone.Good -> colors.successSoft to colors.success
        OfferTone.Off -> colors.line to colors.muted
    }
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = content,
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = DealSpacing.md, vertical = DealSpacing.xxs)
    )
}
