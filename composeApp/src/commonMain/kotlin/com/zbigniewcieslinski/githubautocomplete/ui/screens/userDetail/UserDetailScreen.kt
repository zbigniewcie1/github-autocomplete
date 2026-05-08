package com.zbigniewcieslinski.githubautocomplete.ui.screens.userDetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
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
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ErrorState
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.ProfileBadge
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.MetaRow
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileAvatar
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileDescription
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileScaffold
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileStat
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileStats
import com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail.ProfileTags
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.EffectListener
import com.zbigniewcieslinski.githubautocomplete.designSystem.util.yearOf
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.detail_open_on_github
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_followers
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_following
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_hireable
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_joined
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_repos
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_user
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UserDetailScreen(
    username: String,
    onBack: () -> Unit,
    viewModel: UserDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(username) { viewModel.load(username) }

    EffectListener(viewModel.effects) { effect ->
        when (effect) {
            is UserDetailEffect.OpenUrl -> uriHandler.openUri(effect.url)
        }
    }

    ProfileScaffold(onBack = onBack) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when {
                state.showLoading -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                state.showError ->
                    ErrorState(
                        error = state.error!!,
                        onRetry = { viewModel.onIntent(UserDetailIntent.RetryRequested) },
                    )
                state.showContent ->
                    UserContent(
                        user = state.data!!,
                        onOpenUrl = { viewModel.onIntent(UserDetailIntent.OpenUrlClicked(it)) },
                    )
            }
        }
    }
}

@Composable
private fun UserContent(
    user: UserDetails,
    onOpenUrl: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(24.dp),
    ) {
        item { Avatar(user) }

        user.bio?.takeIf { it.isNotBlank() }?.let { bio ->
            item { ProfileDescription(text = bio) }
        }

        item { Stats(user) }

        item { Tags(user) }

        item { Joined(user) }

        item {
            Actions(htmlUrl = user.htmlUrl, onOpenUrl = onOpenUrl)
        }
    }
}

@Composable
private fun Avatar(user: UserDetails) {
    ProfileAvatar(
        url = user.avatarUrl,
        title = user.name?.takeIf { it.isNotBlank() } ?: user.login,
        subtitle = "@${user.login}",
        avatarSize = 96.dp,
        badges = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileBadge(
                    text = stringResource(Res.string.result_type_user),
                    color = MaterialTheme.colorScheme.primary,
                )
                if (user.hireable) {
                    ProfileBadge(
                        text = stringResource(Res.string.detail_user_hireable),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        },
    )
}

@Composable
private fun Stats(user: UserDetails) {
    ProfileStats(
        stats =
            listOf(
                ProfileStat(user.followers, stringResource(Res.string.detail_user_followers)),
                ProfileStat(user.following, stringResource(Res.string.detail_user_following)),
                ProfileStat(user.publicRepos, stringResource(Res.string.detail_user_repos)),
            ),
    )
}

@Composable
private fun Tags(user: UserDetails) {
    ProfileTags {
        user.company?.takeIf { it.isNotBlank() }?.let {
            MetaRow(icon = Icons.Default.Work, label = "company", value = it)
        }
        user.location?.takeIf { it.isNotBlank() }?.let {
            MetaRow(icon = Icons.Default.LocationOn, label = "location", value = it)
        }
        user.blog?.let {
            MetaRow(icon = Icons.Default.Link, label = "blog", value = it)
        }
        user.twitterUsername?.takeIf { it.isNotBlank() }?.let {
            MetaRow(icon = Icons.Default.AlternateEmail, label = "twitter", value = "@$it")
        }
        user.email?.takeIf { it.isNotBlank() }?.let {
            MetaRow(icon = Icons.Default.Email, label = "email", value = it)
        }
    }
}

@Composable
private fun Joined(user: UserDetails) {
    yearOf(user.createdAt)?.let { year ->
        Text(
            text = stringResource(Res.string.detail_user_joined, year),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Actions(
    htmlUrl: String,
    onOpenUrl: (String) -> Unit,
) {
    BrandedFilledButton(
        onClick = { onOpenUrl(htmlUrl) },
        text = Res.string.detail_open_on_github,
        modifier = Modifier.fillMaxWidth(),
    )
}
