package com.zbigniewcieslinski.githubautocomplete.designSystem.component.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ProfileStat(
    val value: Int,
    val label: String,
)

@Composable
fun ProfileStats(
    stats: List<ProfileStat>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        stats.forEach { stat ->
            StatTile(value = stat.value, label = stat.label)
        }
    }
}
