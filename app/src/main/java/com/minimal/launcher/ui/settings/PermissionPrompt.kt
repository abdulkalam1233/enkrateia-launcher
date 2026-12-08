package com.minimal.launcher.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R

sealed interface PermissionPrompt {
    @get:StringRes val title: Int
    @get:StringRes val body: Int
    @get:StringRes val openLabel: Int
    val copyText: String? get() = null
    @get:StringRes val copyLabel: Int get() = R.string.copy_dns_host

    fun openIntent(context: Context): Intent
    fun fallbackIntent(context: Context): Intent? = null

    data object Accessibility : PermissionPrompt {
        override val title = R.string.prompt_accessibility_title
        override val body = R.string.prompt_accessibility_body
        override val openLabel = R.string.open_accessibility
        override fun openIntent(context: Context) = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

    data object NotificationAccess : PermissionPrompt {
        override val title = R.string.prompt_notification_access_title
        override val body = R.string.prompt_notification_access_body
        override val openLabel = R.string.open_settings
        override fun openIntent(context: Context) = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    data object Grayscale : PermissionPrompt {
        override val title = R.string.prompt_grayscale_title
        override val body = R.string.prompt_grayscale_body
        override val openLabel = R.string.open_color_correction
        override fun openIntent(context: Context) = Intent(COLOR_CORRECTION_ACTION)
        override fun fallbackIntent(context: Context) = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

    data class PrivateDns(val host: String?) : PermissionPrompt {
        override val title = R.string.prompt_private_dns_title
        override val body = R.string.prompt_private_dns_body
        override val openLabel = R.string.open_network_settings
        override val copyText = host
        override val copyLabel = R.string.copy_dns_host
        override fun openIntent(context: Context) = Intent(Settings.ACTION_WIRELESS_SETTINGS)
    }

    private companion object {
        const val COLOR_CORRECTION_ACTION = "com.android.settings.ACCESSIBILITY_COLOR_SPACE_SETTINGS"
    }
}

@Composable
fun PermissionPromptDialog(prompt: PermissionPrompt, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(prompt.title)) },
        text = {
            Column {
                Text(stringResource(prompt.body), style = MaterialTheme.typography.bodyLarge)
                if (prompt is PermissionPrompt.Accessibility) {
                    Text(
                        text = stringResource(R.string.accessibility_restricted),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                prompt.copyText?.let { text ->
                    SelectionContainer {
                        Text(
                            text = text,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { openSettings(context, prompt); onDismiss() }) {
                Text(stringResource(prompt.openLabel))
            }
        },
        dismissButton = {
            prompt.copyText?.let { text ->
                TextButton(onClick = { copy(context, text) }) { Text(stringResource(prompt.copyLabel)) }
            } ?: TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
        },
    )
}

private fun openSettings(context: Context, prompt: PermissionPrompt) {
    val candidates = listOfNotNull(prompt.openIntent(context), prompt.fallbackIntent(context), appDetails(context))
    candidates.firstOrNull { intent ->
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
    }
}

private fun appDetails(context: Context) =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

private fun copy(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(text, text))
    Toast.makeText(context, R.string.copied, Toast.LENGTH_SHORT).show()
}
