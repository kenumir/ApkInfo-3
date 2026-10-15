package com.wt.apkinfo.tv.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text

/** Overscan-safe padding of TV screens (5% horizontally / vertically on a 960x540dp screen). */
val TvScreenPadding = PaddingValues(horizontal = 48.dp, vertical = 27.dp)

@Composable
fun TvSectionLabel(text: String, modifier: Modifier = Modifier) {
	Text(
		text = text.uppercase(),
		style = MaterialTheme.typography.labelLarge,
		color = MaterialTheme.colorScheme.tertiary,
		modifier = modifier.padding(start = 12.dp, top = 16.dp, bottom = 8.dp),
	)
}

/** Side-panel style dialog with a title and a focusable list. */
@Composable
fun TvListDialog(
	title: String,
	onDismiss: () -> Unit,
	width: Dp = 560.dp,
	content: LazyListScope.() -> Unit,
) {
	Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(
			shape = RoundedCornerShape(16.dp),
			colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
			modifier = Modifier
				.width(width)
				.heightIn(max = 480.dp),
		) {
			Column(Modifier.padding(24.dp)) {
				Text(
					text = title,
					style = MaterialTheme.typography.headlineSmall,
					modifier = Modifier.padding(start = 12.dp, bottom = 16.dp),
				)
				LazyColumn(
					verticalArrangement = Arrangement.spacedBy(4.dp),
					contentPadding = PaddingValues(vertical = 4.dp),
					content = content,
				)
			}
		}
	}
}
