package com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.BrandedFilledButton
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.BrandedOutlinedButton
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ErrorState
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.LoadingState
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ProfileBadge
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.MetaRow
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileAvatar
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileDescription
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileScaffold
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileStat
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileStats
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileTags
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.TopicChip
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.EffectListener
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.relativeTime
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.yearOf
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
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_repository
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailEffect.OpenUrl
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailIntent.OpenUrlClicked
import com.zbigniewcieslinski.githubautocomplete.ui.screens.repositoryDetail.RepositoryDetailIntent.RetryRequested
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

    ProfileScaffold(
        onBack = onBack,
    ) { padding ->
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        ) {
            when {
                state.showLoading -> LoadingState()
                state.showError ->
                    ErrorState(
                        error = state.error!!,
                        onRetry = { viewModel.onIntent(RetryRequested) },
                    )

                state.showContent ->
                    RepositoryContent(
                        repo = state.data!!,
                        onOpenUrl = { viewModel.onIntent(OpenUrlClicked(it)) },
                    )
            }
        }
    }
}

@Composable
private fun RepositoryContent(
    repo: RepositoryDetails,
    onOpenUrl: (String) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(24.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            ProfileAvatar(
                url = repo.ownerAvatarUrl,
                title = repo.name,
                subtitle = repo.fullName,
                badges = {
                    ProfileBadge(
                        text = stringResource(Res.string.result_type_repository),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                },
            )
        }

        repo.description?.takeIf { it.isNotBlank() }?.let { description ->
            item { ProfileDescription(text = description) }
        }

        item { Stats(repo) }

        item { Tags(repo) }

        if (repo.topics.isNotEmpty()) {
            item { Topics(repo) }
        }

        item { Timestamps(repo) }

        repo.parentFullName?.let { parent ->
            item {
                Text(
                    text = stringResource(Res.string.detail_repo_forked_from, parent),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        item {
            Actions(
                homepage = repo.homepage,
                htmlUrl = repo.htmlUrl,
                onOpenUrl = onOpenUrl,
            )
        }
    }
}

@Composable
private fun Actions(
    homepage: String?,
    htmlUrl: String,
    onOpenUrl: (String) -> Unit,
) {
    Column {
        homepage?.let { homepage ->
            BrandedOutlinedButton(
                onClick = { onOpenUrl(homepage) },
                text = Res.string.detail_open_homepage,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        BrandedFilledButton(
            onClick = { onOpenUrl(htmlUrl) },
            text = Res.string.detail_open_on_github,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Tags(repo: RepositoryDetails) {
    ProfileTags {
        repo.language?.let { language ->
            MetaRow(
                icon = Icons.Default.Code,
                label = "language",
                value = language,
            )
        }
        repo.licenseSpdxId?.takeIf { it.isNotBlank() && it != "NOASSERTION" }?.let { license ->
            MetaRow(
                icon = Icons.Default.Gavel,
                label = "license",
                value = license,
            )
        }
        repo.defaultBranch?.let { branch ->
            MetaRow(
                icon = Icons.Default.AccountTree,
                label = "default branch",
                value = branch,
            )
        }
    }
}

@Composable
private fun Topics(repo: RepositoryDetails) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.detail_repo_topics),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(items = repo.topics) { topic -> TopicChip(text = topic) }
    }
}

@Composable
private fun Timestamps(repo: RepositoryDetails) {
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
}

@Composable
private fun Stats(repo: RepositoryDetails) {
    ProfileStats(
        stats =
            listOf(
                ProfileStat(repo.stargazersCount, stringResource(Res.string.detail_repo_stars)),
                ProfileStat(repo.forksCount, stringResource(Res.string.detail_repo_forks)),
                ProfileStat(repo.subscribersCount, stringResource(Res.string.detail_repo_watchers)),
                ProfileStat(repo.openIssuesCount, stringResource(Res.string.detail_repo_issues)),
            ),
    )
}

@Composable
private fun FlowRow(
    items: List<String>,
    content: @Composable (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { content(it) }
    }
}
