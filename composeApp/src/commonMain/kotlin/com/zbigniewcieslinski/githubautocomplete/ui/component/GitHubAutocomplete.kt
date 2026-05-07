package com.zbigniewcieslinski.githubautocomplete.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteIntent
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.hint_subtitle
import com.zbigniewcieslinski.githubautocomplete.ui.component.result.SearchResultList
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.EmptyState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.ErrorState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.InitialHintState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.LoadingState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GitHubAutocomplete(
    onResultClick: (htmlUrl: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AutocompleteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is AutocompleteEffect.OpenResult -> onResultClick(effect.htmlUrl)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(Res.string.hint_subtitle),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
        )
        Spacer(Modifier.height(32.dp))
        SearchInputField(
            query = state.query,
            onQueryChange = { viewModel.onIntent(AutocompleteIntent.QueryChanged(it)) },
            onClear = { viewModel.onIntent(AutocompleteIntent.QueryCleared) },
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when {
                state.isLoading -> LoadingState()
                state.showError -> ErrorState(
                    error = state.error!!,
                    onRetry = { viewModel.onIntent(AutocompleteIntent.RetryRequested) },
                )
                state.showResults -> SearchResultList(
                    results = state.results,
                    onItemClick = { result: SearchResult ->
                        viewModel.onIntent(AutocompleteIntent.ResultClicked(result))
                    },
                )
                state.showEmpty -> EmptyState(query = state.query)
                state.showInitialHint -> InitialHintState()
            }
        }
    }
}
