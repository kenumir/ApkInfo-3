package com.wt.apkinfo.ui.details

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wt.apkinfo.core.model.DetailItem

/** List dialog of a "More info" section; tapping an item copies it to the clipboard. */
@Composable
fun DetailItemsDialog(
	title: String,
	items: List<DetailItem>,
	onItemClick: (DetailItem) -> Unit,
	onDismiss: () -> Unit,
) {
	Dialog(onDismissRequest = onDismiss) {
		Surface(
			shape = RoundedCornerShape(28.dp),
			color = MaterialTheme.colorScheme.surfaceContainerHigh,
		) {
			Column {
				Text(
					text = title,
					style = MaterialTheme.typography.headlineSmall,
					modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
				)
				LazyColumn(Modifier.weight(1f, fill = false)) {
					items(items) { item ->
						DetailItemRow(item = item, onClick = { onItemClick(item) })
					}
				}
				Spacer(Modifier.height(16.dp))
			}
		}
	}
}

@Composable
private fun DetailItemRow(item: DetailItem, onClick: () -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable(onClick = onClick)
			.padding(horizontal = 24.dp, vertical = 8.dp),
		verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
		horizontalAlignment = Alignment.Start,
	) {
		item.caption?.let {
			Text(text = it, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
		Text(
			text = item.value,
			fontSize = 16.sp,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(top = if (item.caption != null) 2.dp else 0.dp),
		)
		item.extra?.let {
			Text(
				text = it,
				fontSize = 16.sp,
				color = MaterialTheme.colorScheme.onSurface,
				modifier = Modifier.padding(top = 2.dp),
			)
		}
	}
}
