package com.example.pattern.ui.screens.proLocked

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.itemTitle

@Composable
fun PatternProBanner(onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val gradient = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.6f),
                tertiary.copy(alpha = 0.2f)
            )
        )
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.cardGap),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
      //  tonalElevation = 2.dp,
       shadowElevation = 2.dp
    ) {

        Box(
            modifier = Modifier
                .background(gradient)
                .padding(horizontal = Spacing.content, vertical = Spacing.large)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Crown (now subtle but present)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            primary.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_crown),
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(Spacing.medium))

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        text = "Pattern Pro",
                        style = MaterialTheme.typography.itemTitle,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Advanced analytics & unlimited habits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "$29.99",
                        style = MaterialTheme.typography.titleSmall.emphasized(),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "year",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
