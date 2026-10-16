package com.wt.apkinfo.tv.ui.list

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.list.FilterUi
import com.wt.apkinfo.core.ui.settings.AboutUi
import com.wt.apkinfo.core.ui.text.asString
import com.wt.apkinfo.tv.ui.common.TvListDialog

@Composable
fun TvFilterDialog(
	filter: FilterUi,
	onSelect: (FilterChoice) -> Unit,
	onDismiss: () -> Unit,
) {
	TvListDialog(title = filter.title.asString(), onDismiss = onDismiss, width = 420.dp) {
		items(filter.options) { option ->
			val focusRequester = remember { FocusRequester() }
			if (option.selected) {
				LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
			}
			ListItem(
				selected = option.selected,
				onClick = { onSelect(option.choice) },
				modifier = Modifier.focusRequester(focusRequester),
				leadingContent = {
					Box(Modifier.size(24.dp)) {
						if (option.selected) Icon(painterResource(R.drawable.ic_check_24), contentDescription = null)
					}
				},
				headlineContent = { Text(option.label.asString()) },
			)
		}
	}
}

/** Search input in a dialog - the on-screen keyboard opens only when the user asks for it. */
@Composable
fun TvSearchDialog(query: String, onQueryChange: (String) -> Unit, onDismiss: () -> Unit) {
	val focusRequester = remember { FocusRequester() }
	LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
	Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(
			shape = RoundedCornerShape(16.dp),
			colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
			modifier = Modifier.width(560.dp),
		) {
			Column(Modifier.padding(24.dp)) {
				Text(stringResource(R.string.list_search_hint), style = MaterialTheme.typography.headlineSmall)
				BasicTextField(
					value = query,
					onValueChange = onQueryChange,
					singleLine = true,
					textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
					cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
					keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
					keyboardActions = KeyboardActions(onSearch = { onDismiss() }),
					modifier = Modifier
						.padding(top = 16.dp)
						.fillMaxWidth()
						.focusRequester(focusRequester)
						.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
						.padding(horizontal = 16.dp, vertical = 12.dp),
				)
				androidx.compose.foundation.layout.Row(Modifier.padding(top = 16.dp)) {
					Button(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) }
					if (query.isNotEmpty()) {
						Button(onClick = { onQueryChange("") }, modifier = Modifier.padding(start = 12.dp)) {
							Text(stringResource(R.string.common_clear))
						}
					}
				}
			}
		}
	}
}

@Composable
fun TvAboutDialog(about: AboutUi, onDismiss: () -> Unit) {
	val focusRequester = remember { FocusRequester() }
	LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
	Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(
			shape = RoundedCornerShape(16.dp),
			colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
			modifier = Modifier.width(480.dp),
		) {
			Column(Modifier.padding(24.dp)) {
				Text(stringResource(R.string.about_title), style = MaterialTheme.typography.headlineSmall)
				Text(
					text = stringResource(R.string.about_message, about.versionName),
					style = MaterialTheme.typography.bodyLarge,
					modifier = Modifier.padding(top = 16.dp),
				)
				Button(
					onClick = onDismiss,
					modifier = Modifier
						.padding(top = 24.dp)
						.focusRequester(focusRequester),
				) { Text(stringResource(R.string.common_ok)) }
			}
		}
	}
}
