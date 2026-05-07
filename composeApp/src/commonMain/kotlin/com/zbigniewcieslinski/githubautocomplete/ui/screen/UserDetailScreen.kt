package com.zbigniewcieslinski.githubautocomplete.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.zbigniewcieslinski.githubautocomplete.domain.model.UserDetails
import com.zbigniewcieslinski.githubautocomplete.presentation.state.UserDetailEffect
import com.zbigniewcieslinski.githubautocomplete.presentation.state.UserDetailIntent
import com.zbigniewcieslinski.githubautocomplete.presentation.viewmodel.UserDetailViewModel
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.detail_open_on_github
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_email
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_followers
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_following
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_hireable
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_joined
import com.zbigniewcieslinski.githubautocomplete.resources.detail_user_repos
import com.zbigniewcieslinski.githubautocomplete.resources.result_type_user
import com.zbigniewcieslinski.githubautocomplete.ui.component.detail.DetailScaffold
import com.zbigniewcieslinski.githubautocomplete.ui.component.detail.MetaRow
import com.zbigniewcieslinski.githubautocomplete.ui.component.detail.StatTile
import com.zbigniewcieslinski.githubautocomplete.ui.component.state.ErrorState
import com.zbigniewcieslinski.githubautocomplete.ui.util.yearOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun UserDetailScreen(
    login: String,
    onBack: () -> Unit,
    viewModel: UserDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(login) { viewModel.load(login) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is UserDetailEffect.OpenUrl -> uriHandler.openUri(effect.url)
            }
        }
    }

    DetailScaffold(onBack = onBack) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when {
                state.showLoading -> CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                state.showError -> ErrorState(
                    error = state.error!!,
                    onRetry = { viewModel.onIntent(UserDetailIntent.RetryRequested) },
                )
                state.showContent -> UserContent(
                    user = state.data!!,
                    onOpenUrl = { viewModel.onIntent(UserDetailIntent.OpenUrlClicked(it)) },
                )
            }
        }
    }
}

@Composable
private fun UserContent(user: UserDetails, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        AsyncImage(
            model = user.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = user.name?.takeIf { it.isNotBlank() } ?: user.login,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "@${user.login}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(Res.string.result_type_user),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                )
                if (user.hireable) {
                    Text(
                        text = stringResource(Res.string.detail_user_hireable),
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }

        user.bio?.takeIf { it.isNotBlank() }?.let { bio ->
            Text(
                text = bio,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatTile(value = user.followers, label = stringResource(Res.string.detail_user_followers))
            StatTile(value = user.following, label = stringResource(Res.string.detail_user_following))
            StatTile(value = user.publicRepos, label = stringResource(Res.string.detail_user_repos))
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
            yearOf(user.createdAt)?.let { year ->
                Text(
                    text = stringResource(Res.string.detail_user_joined, year),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { onOpenUrl(user.htmlUrl) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(Res.string.detail_open_on_github)) }
        Spacer(Modifier.width(0.dp))
    }
}
