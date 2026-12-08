package com.minimal.launcher.ui.digest

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import com.minimal.launcher.ui.components.Footnote
import com.minimal.launcher.ui.components.ScreenTitle
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.data.DigestEntry
import com.minimal.launcher.ui.components.Caption
import com.minimal.launcher.ui.components.SectionTitle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun DigestScreen(entries: List<DigestEntry>, onClear: () -> Unit) {
    val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f)) { ScreenTitle(stringResource(R.string.notification_digest)) }
                if (entries.isNotEmpty()) {
                    TextButton(onClick = onClear, modifier = Modifier.padding(top = 16.dp)) { Text(stringResource(R.string.clear_all)) }
                }
            }
        }
        if (entries.isEmpty()) item { Footnote(stringResource(R.string.digest_empty)) }
        entries.groupBy { it.appLabel }.forEach { (appLabel, appEntries) ->
            item(key = "group-$appLabel") {
                SectionTitle(appLabel)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    appEntries.forEach { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (entry.title.isNotBlank()) Text(text = entry.title, style = MaterialTheme.typography.titleSmall)
                            if (entry.text.isNotBlank()) Text(text = entry.text, style = MaterialTheme.typography.bodyMedium)
                            Caption(Instant.ofEpochMilli(entry.postedAt).atZone(ZoneId.systemDefault()).format(formatter))
                        }
                    }
                }
            }
        }
    }
}
