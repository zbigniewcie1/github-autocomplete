package com.zbigniewcieslinski.githubautocomplete.designSystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError.Network
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError.RateLimit
import com.zbigniewcieslinski.githubautocomplete.domain.model.SearchError.Unknown
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.action_retry
import com.zbigniewcieslinski.githubautocomplete.resources.error_network
import com.zbigniewcieslinski.githubautocomplete.resources.error_rate_limit
import com.zbigniewcieslinski.githubautocomplete.resources.error_unknown
import org.jetbrains.compose.resources.stringResource

@Composable
fun ErrorState(
    error: SearchError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message =
        when (error) {
            is Network -> stringResource(Res.string.error_network)
            is RateLimit -> stringResource(Res.string.error_rate_limit)
            is Unknown -> stringResource(Res.string.error_unknown)
        }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            BrandedButton(
                text = Res.string.action_retry,
                onClick = onRetry,
            )
        }
    }
}
