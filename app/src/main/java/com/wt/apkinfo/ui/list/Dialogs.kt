package com.wt.apkinfo.ui.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.di.LocalAppActions
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.model.ThemeMode
import com.wt.apkinfo.core.ui.labelRes

private const val AUTHOR_URL = "https://twitter.com/kenumir"

@Composable
fun ThemeDialog(current: ThemeMode, onSelect: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(stringResource(R.string.app_theme)) },
		text = {
			Column(Modifier.selectableGroup()) {
				ThemeMode.entries.forEach { mode ->
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.heightIn(min = 48.dp)
							.selectable(selected = mode == current, role = Role.RadioButton, onClick = { onSelect(mode) }),
						verticalAlignment = Alignment.CenterVertically,
					) {
						RadioButton(selected = mode == current, onClick = null)
						Text(stringResource(mode.labelRes), modifier = Modifier.padding(start = 16.dp))
					}
				}
			}
		},
		confirmButton = {
			TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
		},
	)
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
	val actions = LocalAppActions.current
	val versionName = LocalAppContainer.current.config.versionName
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(stringResource(R.string.about_app)) },
		text = { Text(stringResource(R.string.about_desc, versionName)) },
		confirmButton = {
			TextButton(onClick = onDismiss) { Text(stringResource(R.string.label_ok)) }
		},
		dismissButton = {
			TextButton(onClick = {
				onDismiss()
				actions.openUrl(AUTHOR_URL)
			}) { Text(stringResource(R.string.about_open)) }
		},
	)
}
