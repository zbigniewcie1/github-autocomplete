package com.zbigniewcieslinski.githubautocomplete.ui.screens.search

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ErrorState
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.LoadingState
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.EffectListener
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult.Repository
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult.User
import com.zbigniewcieslinski.githubautocomplete.navigation.Route
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.RepositoryDetail
import com.zbigniewcieslinski.githubautocomplete.navigation.Route.UserDetail
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.QueryChanged
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.QueryCleared
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.ResultClicked
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.RetryRequested
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.SearchClosed
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.SearchIntent.SearchOpened
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.components.ActiveSearchTopBar
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.components.SearchIntro
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.components.SearchResultList
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.searchStates.EmptyState
import com.zbigniewcieslinski.githubautocomplete.ui.screens.search.searchStates.InitialState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(navController: NavController) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        SearchPanel(
            modifier = Modifier.padding(padding),
            onResultClick = { result ->
                when (result) {
                    is User -> navigate(navController, UserDetail(username = result.login))
                    is Repository ->
                        navigate(
                            navController,
                            RepositoryDetail(owner = result.ownerLogin, name = result.name),
                        )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SearchPanel(
    onResultClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    val sheetState =
        rememberStandardBottomSheetState(
            initialValue = SheetValue.Hidden,
            skipHiddenState = false,
        )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    SheetExpansionHandler(state.isSearchOpen, scaffoldState, keyboardController)

    BackHandler(enabled = state.isSearchOpen) {
        viewModel.onIntent(SearchClosed)
    }

    EffectListener(viewModel.effects) { effect ->
        when (effect) {
            is SearchEffect.OpenResult -> onResultClick(effect.result)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (state.isSearchOpen) {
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
            SearchIntro(
                modifier = Modifier.fillMaxSize(),
                onSearchActive = { viewModel.onIntent(SearchOpened) },
                isSearchActive = state.isSearchOpen,
            )
        }
    }
}

@Composable
private fun SearchSheetContent(
    state: SearchState,
    onRetry: () -> Unit,
    onItemClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isSearching -> LoadingState()
            state.shouldShowError -> ErrorState(error = state.error!!, onRetry = onRetry)
            state.shouldShowNoResultsMessage -> EmptyState(query = state.query)
            state.shouldShowTypingHint -> InitialState()
            state.shouldShowResults ->
                SearchResultList(
                    results = state.results,
                    onItemClick = onItemClick,
                )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun SheetExpansionHandler(
    isSearchActive: Boolean,
    scaffoldState: BottomSheetScaffoldState,
    keyboardController: SoftwareKeyboardController?,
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

private fun navigate(
    navController: NavController,
    route: Route,
) {
    navController.navigate(route)
}
