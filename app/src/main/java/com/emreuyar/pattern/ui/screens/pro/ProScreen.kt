package com.emreuyar.pattern.ui.screens.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.pro.FreeTier
import com.emreuyar.pattern.ui.components.LargeButton
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.LegalLinks
import kotlinx.collections.immutable.ImmutableList

private val FreeColumnWidth = 72.dp
private val ProColumnWidth = 40.dp

/** Where the plans go while they load, so that the page does not jump once they are there. */
private val PlansMinHeight = 240.dp

@Composable
fun ProScreen(
    onClose: () -> Unit,
    viewModel: ProViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) currentOnClose()
    }

    val message = uiState.message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // The content keeps clear of the system bars itself, below its scrolling part.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        ProContent(
            uiState = uiState,
            modifier = Modifier.padding(padding),
            onClose = onClose,
            onPlanSelected = viewModel::onPlanSelected,
            onPurchaseClick = viewModel::onPurchaseClick,
            onRetry = viewModel::loadOffers
        )
    }
}

@Composable
private fun ProContent(
    uiState: ProUiState,
    onPlanSelected: (ProPlan) -> Unit,
    onPurchaseClick: () -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = Spacing.extraSmall)
        ) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = stringResource(R.string.pro_close))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.cardGap)
                .padding(bottom = Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.huge)
        ) {
            ProHeader()
            Box(
                modifier = Modifier.heightIn(min = PlansMinHeight),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.isLoading -> CircularProgressIndicator()
                    uiState.isUnavailable -> StoreUnavailable(onRetry)
                    else -> PlanSelection(uiState.offers, uiState.selectedPlan, onPlanSelected)
                }
            }
            FeatureComparison()
        }
        PurchaseSection(
            selectedPlan = uiState.selectedPlan,
            isEnabled = uiState.canPurchase,
            onPurchaseClick = onPurchaseClick
        )
    }
}

@Composable
private fun ProHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_crown),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(Spacing.small))
        Text(
            text = stringResource(R.string.pro_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.pro_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StoreUnavailable(onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.pro_store_unavailable),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.pro_retry))
        }
    }
}

/** The plans the store sells, in the order of [ProPlan]. */
@Composable
private fun PlanSelection(
    offers: ImmutableList<ProOffer>,
    selectedPlan: ProPlan,
    onPlanSelected: (ProPlan) -> Unit
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(Spacing.cardGap)
    ) {
        offers.forEach { offer ->
            PlanCard(
                offer = offer,
                isSelected = offer.plan == selectedPlan,
                onClick = { onPlanSelected(offer.plan) }
            )
        }
    }
}

@Composable
private fun PlanCard(offer: ProOffer, isSelected: Boolean, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val borderColor = if (isSelected) colorScheme.tertiary else colorScheme.outlineVariant.copy(alpha = 0.3f)

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        color = if (isSelected) colorScheme.tertiary.copy(alpha = 0.04f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(Spacing.content),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = stringResource(offer.plan.titleRes), style = MaterialTheme.typography.itemTitle)
                    if (offer.plan == ProPlan.ANNUAL) BestValueTag()
                }
                val description = offer.monthlyPrice?.let { stringResource(R.string.pro_price_per_month, it) }
                    ?: offer.plan.descriptionRes?.let { stringResource(it) }
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = offer.price, style = MaterialTheme.typography.titleSmall.emphasized())
                Text(
                    text = stringResource(offer.plan.periodRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun BestValueTag() {
    Surface(color = MaterialTheme.colorScheme.tertiary, shape = MaterialTheme.shapes.small) {
        Text(
            text = stringResource(R.string.pro_best_value),
            modifier = Modifier.padding(horizontal = Spacing.small),
            style = MaterialTheme.typography.labelSmall.emphasized(),
            color = MaterialTheme.colorScheme.onTertiary
        )
    }
}

/** What Pro adds, with how much of it the free version offers. */
@Composable
private fun FeatureComparison() {
    Column(modifier = Modifier.padding(horizontal = Spacing.content)) {
        Row(modifier = Modifier.padding(bottom = Spacing.medium)) {
            Text(
                text = stringResource(R.string.pro_features),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.pro_free),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.supportingText,
                modifier = Modifier.width(FreeColumnWidth),
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.pro_pro),
                style = MaterialTheme.typography.labelMedium.emphasized(),
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.width(ProColumnWidth),
                textAlign = TextAlign.Center
            )
        }
        FeatureRow(name = stringResource(R.string.pro_feature_habits), freeAllowance = FreeTier.MAX_HABITS)
        FeatureRow(name = stringResource(R.string.pro_feature_colors), freeAllowance = HabitPalette.freeColors.size)
        FeatureRow(name = stringResource(R.string.pro_feature_insights), freeAllowance = null)
    }
}

/** @param freeAllowance how many of the feature the free version offers, or null if none. */
@Composable
private fun FeatureRow(name: String, freeAllowance: Int?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = freeAllowance?.toString().orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            modifier = Modifier.width(FreeColumnWidth),
            textAlign = TextAlign.Center
        )
        Box(modifier = Modifier.width(ProColumnWidth), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

/** Stays visible below the scrolling content. */
@Composable
private fun PurchaseSection(selectedPlan: ProPlan, isEnabled: Boolean, onPurchaseClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.extraLarge)
            .padding(top = Spacing.small, bottom = Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LargeButton(
            text = stringResource(
                if (selectedPlan.isSubscription) R.string.pro_unlock else R.string.pro_unlock_forever
            ),
            onClick = onPurchaseClick,
            enabled = isEnabled
        )
        Text(
            text = stringResource(
                if (selectedPlan.isSubscription) R.string.pro_subscription_terms else R.string.pro_lifetime_terms
            ),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.supportingText
        )
        LegalLinksRow()
    }
}

@Composable
private fun LegalLinksRow() {
    val links = listOfNotNull(
        LegalLinks.privacyPolicy?.let { R.string.legal_privacy_policy to it },
        LegalLinks.terms?.let { R.string.legal_terms to it }
    )
    if (links.isEmpty()) return

    val uriHandler = LocalUriHandler.current
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
        links.forEach { (label, url) ->
            TextButton(onClick = { uriHandler.openUri(url) }) {
                Text(text = stringResource(label), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private val ProPlan.titleRes: Int
    get() = when (this) {
        ProPlan.MONTHLY -> R.string.pro_monthly
        ProPlan.ANNUAL -> R.string.pro_annual
        ProPlan.LIFETIME -> R.string.pro_lifetime
    }

private val ProPlan.periodRes: Int
    get() = when (this) {
        ProPlan.MONTHLY -> R.string.pro_period_month
        ProPlan.ANNUAL -> R.string.pro_period_year
        ProPlan.LIFETIME -> R.string.pro_period_once
    }

/** Null for a plan that is described by its price per month instead. */
private val ProPlan.descriptionRes: Int?
    get() = when (this) {
        ProPlan.MONTHLY -> R.string.pro_monthly_desc
        ProPlan.ANNUAL -> null
        ProPlan.LIFETIME -> R.string.pro_lifetime_desc
    }
