package com.example.pattern.ui.screens.premium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.LargeButton
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.itemTitle
import com.example.pattern.ui.theme.supportingText

private enum class PremiumPlan { LIFETIME, ANNUAL, MONTHLY }

@Composable
fun PremiumPlanScreen(
    onPurchase: () -> Unit
) {
    var selectedPlan by rememberSaveable { mutableStateOf(PremiumPlan.ANNUAL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.cardGap, vertical = Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.huge)
        ) {
            PremiumHeader()
            PlanSelection(selectedPlan = selectedPlan, onPlanSelected = { selectedPlan = it })
            FeatureComparison()
        }
        PurchaseSection(selectedPlan = selectedPlan, onPurchase = onPurchase)
    }
}

@Composable
private fun PremiumHeader() {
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
            text = stringResource(R.string.premium_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.premium_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PlanSelection(selectedPlan: PremiumPlan, onPlanSelected: (PremiumPlan) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.cardGap)) {
        PlanCard(
            title = stringResource(R.string.premium_lifetime),
            subtitle = stringResource(R.string.premium_lifetime_desc),
            price = "$99.99",
            isSelected = selectedPlan == PremiumPlan.LIFETIME,
            onClick = { onPlanSelected(PremiumPlan.LIFETIME) }
        )
        PlanCard(
            title = stringResource(R.string.premium_annual),
            subtitle = stringResource(R.string.premium_price_per_month, "$2.49"),
            price = "$29.99",
            tag = stringResource(R.string.premium_best_value),
            isSelected = selectedPlan == PremiumPlan.ANNUAL,
            onClick = { onPlanSelected(PremiumPlan.ANNUAL) }
        )
        PlanCard(
            title = stringResource(R.string.premium_monthly),
            subtitle = stringResource(R.string.premium_monthly_desc),
            price = "$4.99",
            isSelected = selectedPlan == PremiumPlan.MONTHLY,
            onClick = { onPlanSelected(PremiumPlan.MONTHLY) }
        )
    }
}

@Composable
private fun FeatureComparison() {
    Column(modifier = Modifier.padding(horizontal = Spacing.content)) {
        Row(modifier = Modifier.padding(bottom = Spacing.medium)) {
            Text(
                stringResource(R.string.premium_features),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.premium_free),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.supportingText,
                modifier = Modifier.width(72.dp),
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.premium_pro),
                style = MaterialTheme.typography.labelMedium.emphasized(),
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.width(40.dp),
                textAlign = TextAlign.Center
            )
        }
        val features = listOf(
            stringResource(R.string.premium_feature_unlimited) to false,
            stringResource(R.string.premium_feature_analysis) to false,
            stringResource(R.string.premium_feature_backup) to false,
            stringResource(R.string.premium_feature_themes) to false
        )
        features.forEach { (name, isFree) ->
            FeatureRow(name = name, isFree = isFree)
        }
    }
}

/** Stays visible below the scrolling content. */
@Composable
private fun PurchaseSection(selectedPlan: PremiumPlan, onPurchase: () -> Unit) {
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
                if (selectedPlan == PremiumPlan.LIFETIME) R.string.premium_unlock_forever
                else R.string.premium_unlock
            ),
            onClick = onPurchase
        )
        Text(
            text = stringResource(R.string.premium_cancel_anytime),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
}

@Composable
fun PlanCard(
    title: String,
    subtitle: String,
    price: String,
    tag: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val borderColor =
        if (isSelected) colorScheme.tertiary else colorScheme.outlineVariant.copy(alpha = 0.3f)

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        color = if (isSelected) colorScheme.tertiary.copy(alpha = 0.04f) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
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
                    Text(
                        title,
                        style = MaterialTheme.typography.itemTitle
                    )
                    if (tag != null) {
                        Surface(color = colorScheme.tertiary, shape = MaterialTheme.shapes.small) {
                            Text(
                                tag,
                                modifier = Modifier.padding(horizontal = Spacing.small),
                                style = MaterialTheme.typography.labelSmall.emphasized(),
                                color = colorScheme.onTertiary
                            )
                        }
                    }
                }
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            Text(
                price,
                style = MaterialTheme.typography.titleSmall.emphasized()
            )
        }
    }
}

@Composable
fun FeatureRow(name: String, isFree: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface
        )
        Icon(
            imageVector = if (isFree) Icons.Rounded.Check else Icons.Rounded.Close,
            contentDescription = null,
            modifier = Modifier
                .size(16.dp)
                .width(40.dp),
            tint = if (isFree) MaterialTheme.colorScheme.supportingText else Color.Transparent
        )
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier
                .size(18.dp)
                .width(40.dp),
            tint = MaterialTheme.colorScheme.tertiary
        )
    }
}
