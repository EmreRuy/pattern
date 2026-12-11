package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.supportingText

/**
 * The last item of an insight's group, which opens more of it. It is set like the choices of the
 * habit form: a [label], with [supporting] text below it if given, a [value] at the end if given,
 * and what it opens after them.
 */
@Composable
internal fun InsightLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.insights_see_details),
    supporting: String? = null,
    value: String? = null
) {
    CardGroupItem(
        modifier = modifier,
        onClick = onClick,
        onClickLabel = label,
        contentPadding = PaddingValues(start = Spacing.content, end = Spacing.medium)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.listItemMinHeight),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.itemTitle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.supportingText
                    )
                }
            }
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.emphasized(),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            OpenDetailsIcon()
        }
    }
}
