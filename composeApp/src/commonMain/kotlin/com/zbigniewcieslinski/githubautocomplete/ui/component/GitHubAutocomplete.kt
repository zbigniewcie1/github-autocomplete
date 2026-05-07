package com.zbigniewcieslinski.githubautocomplete.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteState
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteIntent.*
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.EmptyState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.ErrorState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.SearchPanel
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.LoadingState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.InitialState
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun GitHubAutocomplete(
    onResultClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AutocompleteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Hidden,
        skipHiddenState = false,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    SheetExpansionHandler(state.isSearchActive, scaffoldState, keyboardController)

    BackHandler(enabled = state.isSearchActive) {
        viewModel.onIntent(SearchClosed)
    }

    EventHandler(
        viewModel = viewModel,
        onOpenResult = onResultClick,
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (state.isSearchActive) {
                ActiveSearchTopBar(
                    query = state.query,
                    onBack = { viewModel.onIntent(SearchClosed) },
                    onQueryChange = { viewModel.onIntent(QueryChanged(it)) },
                    onClear = { viewModel.onIntent(QueryCleared) },
                )
            }
        },
    ) { scaffoldPadding ->
        BottomSheetScaffold(
            modifier = Modifier.padding(scaffoldPadding),
            scaffoldState = scaffoldState,
            sheetPeekHeight = 0.dp,
            sheetShadowElevation = 0.dp,
            sheetTonalElevation = 0.dp,
            sheetDragHandle = null,
            sheetSwipeEnabled = false,
            sheetShape = RectangleShape,
            sheetContainerColor = MaterialTheme.colorScheme.background,
            containerColor = MaterialTheme.colorScheme.background,
            sheetContent = {
                SearchSheetContent(
                    state = state,
                    onRetry = { viewModel.onIntent(RetryRequested) },
                    onItemClick = { result -> viewModel.onIntent(ResultClicked(result)) },
                )
            },
        ) {
            SearchPanel(
                modifier = Modifier.fillMaxSize(),
                onSearchActive = { viewModel.onIntent(SearchOpened) },
                isSearchActive = state.isSearchActive,
            )
        }
    }
}

@Composable
private fun SearchSheetContent(
    state: AutocompleteState,
    onRetry: () -> Unit,
    onItemClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> LoadingState()
            state.showError -> ErrorState(error = state.error!!, onRetry = onRetry)
            state.showEmpty -> EmptyState(query = state.query)
            state.showInitialHint -> InitialState()
            state.showResults -> SearchResultList(
                results = state.results,
                onItemClick = onItemClick
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SheetExpansionHandler(
    isSearchActive: Boolean,
    scaffoldState: BottomSheetScaffoldState,
    keyboardController: SoftwareKeyboardController?
) {
    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            scaffoldState.bottomSheetState.expand()
        } else {
            keyboardController?.hide()
            scaffoldState.bottomSheetState.hide()
        }
    }
}

@Composable
private fun EventHandler(
    viewModel: AutocompleteViewModel,
    onOpenResult: (SearchResult) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is AutocompleteEffect.OpenResult -> onOpenResult(effect.result)
                }
            }
        }
    }
}
