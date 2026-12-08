package com.example.pattern.ui.screens.addHabitScreen.components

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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.pattern.ui.theme.HabitPalette
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.rememberAccentTones

@Composable
fun ColorPickerView(selectedColor: String, onColorSelected: (String) -> Unit) {
    val selectedPaletteColor = HabitPalette.closestTo(selectedColor)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 48.dp),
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
                onClick = { onColorSelected(colorHex) }
            )
        }
    }
}

@Composable
private fun ColorOption(colorHex: String, isSelected: Boolean, onClick: () -> Unit) {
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
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = tones.onBase
            )
        }
    }
}
