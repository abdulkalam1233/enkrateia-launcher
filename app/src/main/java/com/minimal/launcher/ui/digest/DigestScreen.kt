package com.minimal.launcher.ui.digest

import androidx.compose.foundation.layout.Column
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
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        item { SectionTitle(stringResource(R.string.notification_digest)) }
        if (entries.isEmpty()) {
            item { Caption(stringResource(R.string.digest_empty)) }
        } else {
            item { TextButton(onClick = onClear) { Text(stringResource(R.string.clear_all)) } }
        }
        entries.groupBy { it.appLabel }.forEach { (appLabel, appEntries) ->
            item(key = "header-$appLabel") {
                Text(text = appLabel, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 16.dp))
            }
            items(appEntries) { entry ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    if (entry.title.isNotBlank()) Text(text = entry.title, style = MaterialTheme.typography.bodyMedium)
                    if (entry.text.isNotBlank()) Caption(entry.text)
                    Caption(Instant.ofEpochMilli(entry.postedAt).atZone(ZoneId.systemDefault()).format(formatter))
                }
            }
        }
    }
}
