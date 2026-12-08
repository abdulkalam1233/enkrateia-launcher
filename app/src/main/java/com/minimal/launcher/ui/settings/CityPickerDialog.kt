package com.minimal.launcher.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.data.CitySuggestion
import com.minimal.launcher.domain.WeatherCity
import kotlinx.coroutines.delay

private sealed interface CitySearch {
    data object Idle : CitySearch
    data object Loading : CitySearch
    data object Offline : CitySearch
    data class Results(val suggestions: List<CitySuggestion>) : CitySearch
}

@Composable
fun CityPickerDialog(
    current: WeatherCity?,
    search: suspend (String) -> List<CitySuggestion>?,
    onPick: (WeatherCity?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var state by remember { mutableStateOf<CitySearch>(CitySearch.Idle) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(query) {
        if (query.trim().length < MIN_QUERY_LENGTH) {
            state = CitySearch.Idle
            return@LaunchedEffect
        }
        delay(SEARCH_DEBOUNCE_MILLIS)
        state = CitySearch.Loading
        state = search(query)?.let(CitySearch::Results) ?: CitySearch.Offline
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.weather_city)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.city_search_hint)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        if (state == CitySearch.Loading) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
                Box(modifier = Modifier.heightIn(min = 120.dp, max = 360.dp).padding(top = 8.dp)) {
                    CitySearchBody(state = state, current = current, onPick = onPick)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
        dismissButton = {
            if (current != null) {
                TextButton(onClick = { onPick(null) }) { Text(stringResource(R.string.city_remove)) }
            }
        },
    )
}

@Composable
private fun CitySearchBody(state: CitySearch, current: WeatherCity?, onPick: (WeatherCity?) -> Unit) {
    when (state) {
        CitySearch.Idle -> Hint(
            current?.let { stringResource(R.string.city_current, it.name) } ?: stringResource(R.string.city_search_detail),
        )
        CitySearch.Loading -> Unit
        CitySearch.Offline -> Hint(stringResource(R.string.city_offline))
        is CitySearch.Results ->
            if (state.suggestions.isEmpty()) Hint(stringResource(R.string.city_not_found))
            else LazyColumn {
                items(state.suggestions) { suggestion -> CityRow(suggestion, onClick = { onPick(suggestion.city) }) }
            }
    }
}

@Composable
private fun CityRow(suggestion: CitySuggestion, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(suggestion.city.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        if (suggestion.region.isNotEmpty()) {
            Text(suggestion.region, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
    )
}

private const val MIN_QUERY_LENGTH = 2
private const val SEARCH_DEBOUNCE_MILLIS = 350L
