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
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.settings.AboutUi
import com.wt.apkinfo.core.ui.settings.ThemeOptionUi
import com.wt.apkinfo.core.ui.text.asString

@Composable
fun ThemeDialog(
	options: List<ThemeOptionUi>,
	current: ThemeMode,
	onSelect: (ThemeMode) -> Unit,
	onDismiss: () -> Unit,
) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(stringResource(R.string.theme_title)) },
		text = {
			Column(Modifier.selectableGroup()) {
				options.forEach { option ->
					val selected = option.mode == current
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.heightIn(min = 48.dp)
							.selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(option.mode) }),
						verticalAlignment = Alignment.CenterVertically,
					) {
						RadioButton(selected = selected, onClick = null)
						Text(option.label.asString(), modifier = Modifier.padding(start = 16.dp))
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
fun AboutDialog(about: AboutUi, onOpenAuthor: () -> Unit, onDismiss: () -> Unit) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(stringResource(R.string.about_title)) },
		text = { Text(stringResource(R.string.about_message, about.versionName)) },
		confirmButton = {
			TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) }
		},
		dismissButton = {
			TextButton(onClick = onOpenAuthor) { Text(stringResource(R.string.about_author_link)) }
		},
	)
}
