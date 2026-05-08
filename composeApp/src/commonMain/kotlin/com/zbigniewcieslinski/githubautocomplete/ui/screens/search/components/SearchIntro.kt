package com.zbigniewcieslinski.githubautocomplete.ui.screens.search.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zbigniewcieslinski.githubautocomplete.resources.Res
import com.zbigniewcieslinski.githubautocomplete.resources.hint_headline_first
import com.zbigniewcieslinski.githubautocomplete.resources.hint_headline_second
import com.zbigniewcieslinski.githubautocomplete.resources.hint_subtitle
import com.zbigniewcieslinski.githubautocomplete.resources.pointer
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchIntro(
    modifier: Modifier = Modifier,
    isSearchActive: Boolean = false,
    onSearchActive: () -> Unit,
) {
    AnimatedVisibility(
        visible = !isSearchActive,
        exit = fadeOut(),
        enter = fadeIn(),
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(vertical = 24.dp),
            verticalArrangement =
                Arrangement.spacedBy(
                    space = 24.dp,
                    alignment = Alignment.Top,
                ),
            modifier =
                modifier
                    .padding(16.dp)
                    .fillMaxSize(),
        ) {
            item {
                Tagline()
            }

            item {
                SearchBarPlaceholder(
                    modifier =
                        Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth(),
                    onClick = onSearchActive,
                )
            }

            item {
                Image(
                    painter = painterResource(Res.drawable.pointer),
                    contentDescription = null,
                    modifier = Modifier.size(140.dp),
                )
            }
        }
    }
}

@Composable
private fun Tagline() {
    Column(
        modifier =
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(Res.string.hint_subtitle),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(Res.string.hint_headline_first),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = stringResource(Res.string.hint_headline_second),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
        )
    }
}
