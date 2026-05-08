package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.zbigniewcieslinski.githubautocomplete.domain.model.RepositoryDetails
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.detail_open_homepage
import com.zbigniewcieslinski.githubautocomplete.resources.detail_open_on_github
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_created
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_forked_from
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_forks
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_issues
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_pushed
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_stars
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_topics
import com.zbigniewcieslinski.githubautocomplete.resources.detail_repo_watchers
import com.zbigniewcieslinski.githubautocomplete.resources.result_archived
import com.zbigniewcieslinski.githubautocomplete.resources.result_fork
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_repository
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailIntent.*
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailEffect.OpenUrl
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileScaffold
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.MetaRow
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.StatTile
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.TopicChip
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ErrorState
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.EffectListener
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.relativeTime
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.yearOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RepositoryDetailScreen(
    owner: String,
    name: String,
    onBack: () -> Unit,
    viewModel: RepositoryDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(owner, name) { viewModel.load(owner, name) }

    EffectListener(viewModel.effects) { effect ->
        when (effect) {
            is OpenUrl -> uriHandler.openUri(effect.url)
        }
    }

    ProfileScaffold(onBack = onBack) { padding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.showLoading -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                state.showError -> ErrorState(
                    error = state.error!!,
                    onRetry = { viewModel.onIntent(RetryRequested) },
                )
                state.showContent -> RepositoryContent(
                    repo = state.data!!,
                    onOpenUrl = { viewModel.onIntent(OpenUrlClicked(it)) },
                )
            }
        }
    }
}

@Composable
private fun RepositoryContent(repo: RepositoryDetails, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AsyncImage(
                model = repo.ownerAvatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = repo.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = repo.fullName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(Res.string.result_type_repository),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
            )
            if (repo.archived) {
                Text(
                    text = stringResource(Res.string.result_archived),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                )
            }
            if (repo.fork) {
                Text(
                    text = stringResource(Res.string.result_fork),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }

        repo.description?.takeIf { it.isNotBlank() }?.let { description ->
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatTile(value = repo.stargazersCount, label = stringResource(Res.string.detail_repo_stars))
            StatTile(value = repo.forksCount, label = stringResource(Res.string.detail_repo_forks))
            StatTile(value = repo.subscribersCount, label = stringResource(Res.string.detail_repo_watchers))
            StatTile(value = repo.openIssuesCount, label = stringResource(Res.string.detail_repo_issues))
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repo.language?.let { language ->
                MetaRow(icon = Icons.Default.Code, label = "language", value = language)
            }
            repo.licenseSpdxId?.takeIf { it.isNotBlank() && it != "NOASSERTION" }?.let { license ->
                MetaRow(icon = Icons.Default.Gavel, label = "license", value = license)
            }
            repo.defaultBranch?.let { branch ->
                MetaRow(icon = Icons.Default.AccountTree, label = "default branch", value = branch)
            }
        }

        if (repo.topics.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.detail_repo_topics),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(items = repo.topics) { topic -> TopicChip(text = topic) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            yearOf(repo.createdAt)?.let { year ->
                Text(
                    text = stringResource(Res.string.detail_repo_created, year),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            relativeTime(repo.pushedAt)?.let { age ->
                Text(
                    text = stringResource(Res.string.detail_repo_pushed, age),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        repo.parentFullName?.let { parent ->
            Text(
                text = stringResource(Res.string.detail_repo_forked_from, parent),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(4.dp))
        repo.homepage?.let { homepage ->
            OutlinedButton(
                onClick = { onOpenUrl(homepage) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(Res.string.detail_open_homepage)) }
        }
        Button(
            onClick = { onOpenUrl(repo.htmlUrl) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(Res.string.detail_open_on_github)) }
    }
}

@Composable
private fun FlowRow(items: List<String>, content: @Composable (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { content(it) }
    }
}
