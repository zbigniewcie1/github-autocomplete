package com.zbigniewcieslinski.githubautocomplete.ui.component.result

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult

@Composable
fun SearchResultList(
    results: List<SearchResult>,
    onItemClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items = results, key = { item ->
            when (item) {
                is SearchResult.User -> "u-${item.id}"
                is SearchResult.Repository -> "r-${item.id}"
            }
        }) { result ->
            SearchResultItem(result = result, onClick = onItemClick)
        }
    }
}
