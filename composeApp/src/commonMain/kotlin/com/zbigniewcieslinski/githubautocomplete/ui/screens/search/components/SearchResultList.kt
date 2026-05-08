package com.zbigniewcieslinski.githubautocomplete.ui.screens.search.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchResult
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_repository
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_user
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchResultList(
    results: List<SearchResult>,
    onItemClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(
            items = results,
            key = { item ->
                when (item) {
                    is SearchResult.User -> "u-${item.id}"
                    is SearchResult.Repository -> "r-${item.id}"
                }
            }
        ) { result ->
            SearchResultItem(
                result = result,
                onClick = onItemClick
            )
        }
    }
}

@Composable
fun SearchResultItem(
    result: SearchResult,
    onClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    val avatarUrl = when (result) {
        is SearchResult.User -> result.avatarUrl
        is SearchResult.Repository -> result.ownerAvatarUrl
    }
    val typeText = when (result) {
        is SearchResult.User -> stringResource(Res.string.result_type_user)
        is SearchResult.Repository -> stringResource(Res.string.result_type_repository)
    }
    val typeColor = when (result) {
        is SearchResult.User -> MaterialTheme.colorScheme.primary
        is SearchResult.Repository -> MaterialTheme.colorScheme.secondary
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(result) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        AsyncImage(
            model = avatarUrl,
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ResultType(typeText, typeColor, result)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.CallMade,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ResultType(
    typeText: String,
    typeColor: Color,
    result: SearchResult
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ResultTypeBadge(typeText, typeColor)
        if (result is SearchResult.Repository) {
            Text(
                text = result.fullName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ResultTypeBadge(typeText: String, typeColor: Color) {
    Surface(
        color = typeColor.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = typeText,
            color = typeColor,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(4.dp)
        )
    }
}
