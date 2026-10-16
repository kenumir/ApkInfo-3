package com.wt.apkinfo.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wt.apkinfo.BuildConfig
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.ui.theme.LocalExtraColors
import kotlin.math.roundToInt

private val SearchBarHeight = 48.dp
private val SearchBarVerticalMargin = 8.dp

/**
 * Rounded search bar from v2 that scrolls away with the list and comes back on scroll up
 * (like the `scroll|enterAlways` toolbar in v2).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingSearchBar(
	scrollState: TopAppBarState,
	active: Boolean,
	query: String,
	onActivate: () -> Unit,
	onClose: () -> Unit,
	onQueryChange: (String) -> Unit,
	onThemeClick: () -> Unit,
	onAboutClick: () -> Unit,
) {
	val totalHeightPx = with(LocalDensity.current) { (SearchBarHeight + SearchBarVerticalMargin * 2).toPx() }
	SideEffect {
		if (scrollState.heightOffsetLimit != -totalHeightPx) scrollState.heightOffsetLimit = -totalHeightPx
	}
	Layout(
		content = {
			SearchBar(active, query, onActivate, onClose, onQueryChange, onThemeClick, onAboutClick)
		},
		modifier = Modifier.clipToBounds(),
	) { measurables, constraints ->
		val placeable = measurables.first().measure(constraints.copy(minHeight = 0))
		val offset = scrollState.heightOffset.roundToInt()
		val height = (placeable.height + offset).coerceAtLeast(0)
		layout(placeable.width, height) { placeable.place(0, offset) }
	}
}

@Composable
private fun SearchBar(
	active: Boolean,
	query: String,
	onActivate: () -> Unit,
	onClose: () -> Unit,
	onQueryChange: (String) -> Unit,
	onThemeClick: () -> Unit,
	onAboutClick: () -> Unit,
) {
	val contentColor = MaterialTheme.colorScheme.onSurface
	Surface(
		shape = CircleShape,
		color = LocalExtraColors.current.searchBar,
		contentColor = contentColor,
		modifier = Modifier
			.padding(horizontal = 16.dp, vertical = SearchBarVerticalMargin)
			.fillMaxWidth()
			.height(SearchBarHeight),
	) {
		Row(verticalAlignment = Alignment.CenterVertically) {
			IconButton(onClick = if (active) onClose else onActivate) {
				Icon(
					painter = painterResource(if (active) R.drawable.ic_arrow_back_white_24dp else R.drawable.ic_search_suggest),
					contentDescription = stringResource(if (active) R.string.common_back else R.string.common_search),
				)
			}
			if (active) {
				SearchField(query = query, onQueryChange = onQueryChange, modifier = Modifier.weight(1f))
				if (query.isNotEmpty()) {
					IconButton(onClick = { onQueryChange("") }) {
						Icon(painterResource(R.drawable.ic_clear_white_24dp), stringResource(R.string.common_clear))
					}
				}
			} else {
				Text(
					text = stringResource(R.string.app_name) + " - " + stringResource(R.string.list_search_hint),
					fontSize = 16.sp,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier
						.weight(1f)
						.clickable(onClick = onActivate)
						.padding(vertical = 12.dp),
				)
			}
			OverflowMenu(onThemeClick = onThemeClick, onAboutClick = onAboutClick)
		}
	}
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
	val focusRequester = remember { FocusRequester() }
	val keyboard = LocalSoftwareKeyboardController.current
	LaunchedEffect(Unit) { focusRequester.requestFocus() }

	val textColor = MaterialTheme.colorScheme.onSurface
	BasicTextField(
		value = query,
		onValueChange = onQueryChange,
		singleLine = true,
		textStyle = TextStyle(fontSize = 16.sp, color = textColor),
		cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
		keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
		keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
		modifier = modifier
			.padding(horizontal = 4.dp)
			.focusRequester(focusRequester),
		decorationBox = { innerTextField ->
			Box(contentAlignment = Alignment.CenterStart) {
				if (query.isEmpty()) {
					Text(
						text = stringResource(R.string.list_search_hint),
						fontSize = 16.sp,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						maxLines = 1,
					)
				}
				innerTextField()
			}
		},
	)
}

@Composable
private fun OverflowMenu(onThemeClick: () -> Unit, onAboutClick: () -> Unit) {
	var expanded by rememberSaveable { mutableStateOf(false) }
	Box {
		IconButton(onClick = { expanded = true }) {
			Icon(painterResource(R.drawable.ic_more_vert), contentDescription = null)
		}
		DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
			DropdownMenuItem(
				text = { Text(stringResource(R.string.theme_title)) },
				onClick = {
					expanded = false
					onThemeClick()
				},
			)
			DropdownMenuItem(
				text = { Text(stringResource(R.string.about_menu)) },
				onClick = {
					expanded = false
					onAboutClick()
				},
			)
			if (BuildConfig.DEBUG) {
				DropdownMenuItem(
					text = { Text("Test error") },
					onClick = { throw RuntimeException("Test error") },
				)
			}
		}
	}
}
