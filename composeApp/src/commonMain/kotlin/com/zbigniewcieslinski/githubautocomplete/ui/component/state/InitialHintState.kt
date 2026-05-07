package com.zbigniewcieslinski.githubautocomplete.ui.component.state

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.zbigniewcieslinski.githubautocomplete.ui.component.SearchBarPlaceholder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchPanel(
    modifier: Modifier = Modifier,
    isSearchActive: Boolean = false,
    onSearchActive: () -> Unit,
) {
    AnimatedVisibility(
        visible = !isSearchActive,
        exit = fadeOut(),
        enter = fadeIn()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = 24.dp,
                alignment = Alignment.CenterVertically
            ),
            modifier = modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {

            Tagline()

            SearchBarPlaceholder(onClick = onSearchActive)

            Image(
                painter = painterResource(Res.drawable.pointer),
                contentDescription = null,
                modifier = Modifier.size(140.dp)
            )
        }
    }
}

@Composable
private fun Tagline() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(Res.string.hint_subtitle),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.hint_headline_first),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black
        )
        Text(
            text = stringResource(Res.string.hint_headline_second),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
        )
    }
}
