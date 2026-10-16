package com.wt.apkinfo.ui.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wt.apkinfo.core.ui.details.DetailRowUi
import com.wt.apkinfo.core.ui.details.DetailSectionUi
import com.wt.apkinfo.core.ui.details.clipboardText
import com.wt.apkinfo.core.ui.text.asString

/** List dialog of a "More info" section; tapping a row copies it to the clipboard. */
@Composable
fun DetailRowsDialog(
	section: DetailSectionUi,
	onCopy: (String) -> Unit,
	onDismiss: () -> Unit,
) {
	Dialog(onDismissRequest = onDismiss) {
		Surface(
			shape = RoundedCornerShape(28.dp),
			color = MaterialTheme.colorScheme.surfaceContainerHigh,
		) {
			Column {
				Text(
					text = section.title.asString(),
					style = MaterialTheme.typography.headlineSmall,
					modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
				)
				LazyColumn(Modifier.weight(1f, fill = false)) {
					items(section.rows) { row ->
						val text = row.clipboardText()
						DetailRow(row = row, onClick = { onCopy(text) })
					}
				}
				Spacer(Modifier.height(16.dp))
			}
		}
	}
}

@Composable
private fun DetailRow(row: DetailRowUi, onClick: () -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable(onClick = onClick)
			.padding(horizontal = 24.dp, vertical = 8.dp),
		verticalArrangement = Arrangement.Center,
	) {
		row.caption?.let {
			Text(text = it.asString(), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
		Text(
			text = row.value.asString(),
			fontSize = 16.sp,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(top = if (row.caption != null) 2.dp else 0.dp),
		)
		row.extra?.let {
			Text(
				text = it.asString(),
				fontSize = 16.sp,
				color = MaterialTheme.colorScheme.onSurface,
				modifier = Modifier.padding(top = 2.dp),
			)
		}
	}
}
