package com.wt.apkinfo.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.list.FilterUi
import com.wt.apkinfo.core.ui.text.asString
import com.wt.apkinfo.ui.theme.LocalExtraColors

private val GroupRadius = 9.dp

/** Single choice list in a bordered group - the v2 filter bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
	filter: FilterUi,
	onSelect: (FilterChoice) -> Unit,
	onDismiss: () -> Unit,
) {
	val colors = LocalExtraColors.current
	val options = filter.options
	ModalBottomSheet(
		onDismissRequest = onDismiss,
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
	) {
		Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
			Text(text = filter.title.asString(), style = MaterialTheme.typography.titleLarge)
			Column(
				Modifier
					.padding(top = 16.dp)
					.border(1.dp, colors.filterDivider, RoundedCornerShape(GroupRadius))
					.padding(1.dp)
					.selectableGroup()
			) {
				options.forEachIndexed { index, option ->
					val shape = when (index) {
						0 -> RoundedCornerShape(topStart = GroupRadius, topEnd = GroupRadius)
						options.lastIndex -> RoundedCornerShape(bottomStart = GroupRadius, bottomEnd = GroupRadius)
						else -> RectangleShape
					}
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.heightIn(min = 48.dp)
							.clip(shape)
							.background(if (option.selected) colors.filterChip else Color.Transparent)
							.selectable(
								selected = option.selected,
								role = Role.RadioButton,
								onClick = { onSelect(option.choice) },
							)
							.padding(horizontal = 16.dp, vertical = 8.dp),
						verticalAlignment = Alignment.CenterVertically,
					) {
						Box(Modifier.padding(start = 16.dp).size(24.dp)) {
							if (option.selected) {
								Icon(
									painter = painterResource(R.drawable.ic_check_24),
									contentDescription = null,
									tint = colors.filterChipContent,
								)
							}
						}
						Text(
							text = option.label.asString(),
							fontSize = 16.sp,
							modifier = Modifier.padding(start = 16.dp),
						)
					}
					if (index < options.lastIndex) {
						HorizontalDivider(color = colors.filterDivider)
					}
				}
			}
		}
	}
}
