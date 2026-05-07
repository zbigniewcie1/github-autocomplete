package com.zbigniewcieslinski.githubautocomplete.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteIntent
import com.zbigniewcieslinski.githubautocomplete.presentation.state.AutocompleteState
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.AutocompleteViewModel
import com.zbigniewcieslinski.githubautocomplete.ui.component.result.SearchResultList
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.EmptyState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.ErrorState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.InitialHintState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.LoadingState
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.TypeHintState
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun GitHubAutocomplete(
    onResultClick: (htmlUrl: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AutocompleteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isSearchActive by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Hidden,
        skipHiddenState = false,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            scaffoldState.bottomSheetState.expand()
        } else {
            keyboardController?.hide()
            scaffoldState.bottomSheetState.hide()
        }
    }

    BackHandler(enabled = isSearchActive) {
        isSearchActive = false
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is AutocompleteEffect.OpenResult -> {
                        isSearchActive = false
                        onResultClick(effect.htmlUrl)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AnimatedContent(
                targetState = isSearchActive,
                transitionSpec = {
                    slideInVertically { -it } togetherWith slideOutVertically { -it }
                },
                label = "TopBarSwitch",
            ) { active ->
                if (active) {
                    ActiveSearchTopBar(
                        query = state.query,
                        onQueryChange = { viewModel.onIntent(AutocompleteIntent.QueryChanged(it)) },
                        onBack = { isSearchActive = false },
                        onClear = { viewModel.onIntent(AutocompleteIntent.QueryCleared) },
                    )
                } else {
                    SearchTriggerSurface(onClick = { isSearchActive = true })
                }
            }
        },
    ) { scaffoldPadding ->
        BottomSheetScaffold(
            modifier = Modifier.padding(scaffoldPadding),
            scaffoldState = scaffoldState,
            sheetPeekHeight = 0.dp,
            sheetSwipeEnabled = false,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            sheetShadowElevation = 0.dp,
            sheetTonalElevation = 0.dp,
            containerColor = MaterialTheme.colorScheme.background,
            sheetDragHandle = null,
            sheetContent = {
                SearchSheetContent(
                    state = state,
                    onRetry = { viewModel.onIntent(AutocompleteIntent.RetryRequested) },
                    onItemClick = { result ->
                        viewModel.onIntent(AutocompleteIntent.ResultClicked(result))
                    },
                )
            },
        ) {
            InitialHintState(modifier = Modifier.fillMaxSize())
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
            state.showResults -> SearchResultList(results = state.results, onItemClick = onItemClick)
            state.showEmpty -> EmptyState(query = state.query)
            state.showInitialHint -> TypeHintState()
        }
    }
}
