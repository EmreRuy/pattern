package com.emreuyar.pattern.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.OpenSourceLibrary
import com.emreuyar.pattern.ui.components.PageTopBar
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.groupItemShape
import com.emreuyar.pattern.ui.theme.listTitle

@Composable
fun LicensesScreen(
    onBack: () -> Unit,
    viewModel: LicensesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = { PageTopBar(stringResource(R.string.licenses_title), onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding + PaddingValues(horizontal = Spacing.cardGap, vertical = Spacing.small),
            verticalArrangement = Arrangement.spacedBy(Spacing.groupGap)
        ) {
            itemsIndexed(items = uiState.libraries, key = { _, library -> library.id }) { index, library ->
                LibraryItem(
                    library = library,
                    shape = groupItemShape(index, uiState.libraries.size),
                    onClick = { viewModel.onLibraryClick(library) }
                )
            }
        }
    }

    uiState.selectedLibrary?.let { library ->
        LicenseSheet(library = library, onDismiss = viewModel::onLicenseDismiss)
    }
}

@Composable
private fun LibraryItem(library: OpenSourceLibrary, shape: Shape, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = AppTheme.extendedColors.card
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = Sizes.listItemMinHeight)
                .padding(horizontal = Spacing.content, vertical = Spacing.medium),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = library.name, style = MaterialTheme.typography.listTitle)
            Text(
                text = listOfNotNull(library.version, library.license.name).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LicenseSheet(library: OpenSourceLibrary, onDismiss: () -> Unit) {
    val license = library.license

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.extendedColors.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.extraLarge)
                .padding(bottom = Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Text(text = library.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = license.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            license.url?.let { LicenseLink(it) }
            license.text?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LicenseLink(url: String) {
    val linkStyles = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
    Text(
        text = buildAnnotatedString {
            withLink(LinkAnnotation.Url(url, linkStyles)) { append(url) }
        },
        style = MaterialTheme.typography.bodySmall
    )
}
