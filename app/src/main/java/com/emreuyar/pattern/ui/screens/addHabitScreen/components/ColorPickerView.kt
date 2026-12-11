package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import kotlinx.collections.immutable.ImmutableSet

private val LockIconSize = 18.dp

/** The palette; a tap on one of the [lockedColors] asks for Pro instead of picking it. */
@Composable
fun ColorPickerView(
    selectedColor: String,
    lockedColors: ImmutableSet<String>,
    onColorSelected: (String) -> Unit
) {
    val selectedPaletteColor = HabitPalette.closestTo(selectedColor)

    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(horizontal = Spacing.content, vertical = Spacing.small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.large)
    ) {
        items(HabitPalette.colors) { colorHex ->
            ColorOption(
                colorHex = colorHex,
                isSelected = colorHex == selectedPaletteColor,
                isLocked = colorHex in lockedColors,
                onClick = { onColorSelected(colorHex) }
            )
        }
    }
}

@Composable
private fun ColorOption(colorHex: String, isSelected: Boolean, isLocked: Boolean, onClick: () -> Unit) {
    val tones = rememberAccentTones(habitColor(colorHex))

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(tones.base)
            .testTag("color_$colorHex")
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            isSelected -> Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = tones.onBase
            )

            isLocked -> Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = stringResource(R.string.pro_color_locked),
                modifier = Modifier.size(LockIconSize),
                tint = tones.onBase
            )
        }
    }
}
