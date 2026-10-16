package com.wt.apkinfo.tv.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.domain.filter.FilterKind
import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.format.Formatters
import com.wt.apkinfo.core.ui.icons.AppIcon
import com.wt.apkinfo.core.ui.list.AppListUiState
import com.wt.apkinfo.core.ui.list.AppListViewModel
import com.wt.apkinfo.core.ui.list.FilterUi
import com.wt.apkinfo.core.ui.list.KeepListAtTop
import com.wt.apkinfo.core.ui.settings.AboutUi
import com.wt.apkinfo.core.ui.text.asString
import com.wt.apkinfo.tv.ui.common.FOCUS_RETRY_FRAMES
import com.wt.apkinfo.tv.ui.common.TvFocusScaleRoom
import com.wt.apkinfo.tv.ui.common.TvScreenPadding
import com.wt.apkinfo.tv.ui.common.TvSectionLabel

@Composable
fun TvAppListScreen(viewModel: AppListViewModel, about: AboutUi, onAppClick: (String) -> Unit) {
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	val query by viewModel.query.collectAsStateWithLifecycle()
	TvAppListContent(
		state = state,
		query = query,
		about = about,
		onQueryChange = viewModel::onQueryChange,
		onFilterChoice = viewModel::onFilterChoice,
		onAppClick = onAppClick,
	)
}

/**
 * TV home: filters, search and about in a left column, applications on the right.
 * Everything is reachable with the D-pad; options open in dialogs instead of bottom sheets.
 */
@Composable
fun TvAppListContent(
	state: AppListUiState,
	query: String,
	about: AboutUi,
	onQueryChange: (String) -> Unit,
	onFilterChoice: (FilterChoice) -> Unit,
	onAppClick: (String) -> Unit,
) {
	var openFilter by rememberSaveable { mutableStateOf<FilterKind?>(null) }
	var showSearch by rememberSaveable { mutableStateOf(false) }
	var showAbout by rememberSaveable { mutableStateOf(false) }

	Row(
		Modifier
			.fillMaxSize()
			.padding(TvScreenPadding)
	) {
		SidePanel(
			filters = state.filters,
			query = query,
			onSearchClick = { showSearch = true },
			onFilterClick = { openFilter = it },
			onAboutClick = { showAbout = true },
			modifier = Modifier.width(280.dp),
		)
		Spacer(Modifier.width(24.dp))
		AppsColumn(state = state, onAppClick = onAppClick, modifier = Modifier.weight(1f))
	}

	state.filters.firstOrNull { it.kind == openFilter }?.let { filter ->
		TvFilterDialog(
			filter = filter,
			onSelect = { choice ->
				onFilterChoice(choice)
				openFilter = null
			},
			onDismiss = { openFilter = null },
		)
	}
	if (showSearch) {
		TvSearchDialog(query = query, onQueryChange = onQueryChange, onDismiss = { showSearch = false })
	}
	if (showAbout) {
		TvAboutDialog(about = about, onDismiss = { showAbout = false })
	}
}

@Composable
private fun SidePanel(
	filters: List<FilterUi>,
	query: String,
	onSearchClick: () -> Unit,
	onFilterClick: (FilterKind) -> Unit,
	onAboutClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(4.dp),
		contentPadding = PaddingValues(vertical = TvFocusScaleRoom),
	) {
		item {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.padding(start = 12.dp, bottom = 16.dp),
			) {
				Image(
					painter = painterResource(R.drawable.ic_app_icon_web),
					contentDescription = null,
					modifier = Modifier.size(40.dp),
				)
				Text(
					text = stringResource(R.string.app_name),
					style = MaterialTheme.typography.titleLarge,
					modifier = Modifier.padding(start = 12.dp),
				)
			}
		}
		item {
			ListItem(
				selected = false,
				onClick = onSearchClick,
				leadingContent = { Icon(painterResource(R.drawable.ic_search_suggest), contentDescription = null) },
				headlineContent = {
					Text(
						text = query.ifEmpty { stringResource(R.string.list_search_hint) },
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
					)
				},
			)
		}
		item { TvSectionLabel(stringResource(R.string.list_filters_header)) }
		items(filters, key = { it.kind }) { filter ->
			ListItem(
				selected = false,
				onClick = { onFilterClick(filter.kind) },
				overlineContent = { Text(filter.title.asString()) },
				headlineContent = { Text(filter.selected.label.asString(), maxLines = 1) },
				trailingContent = { Icon(painterResource(R.drawable.ic_arrow_drop_down_24), contentDescription = null) },
			)
		}
		item { Spacer(Modifier.height(16.dp)) }
		item {
			ListItem(
				selected = false,
				onClick = onAboutClick,
				leadingContent = { Icon(painterResource(R.drawable.ic_info_outline_action), contentDescription = null) },
				headlineContent = { Text(stringResource(R.string.about_menu)) },
			)
		}
	}
}

@Composable
private fun AppsColumn(state: AppListUiState, onAppClick: (String) -> Unit, modifier: Modifier = Modifier) {
	val listState = rememberLazyListState()
	// One-shot focus target: the first app on start, the clicked app after coming back from details.
	var pendingFocus by rememberSaveable { mutableStateOf<String?>(null) }
	var initialFocusDone by rememberSaveable { mutableStateOf(false) }
	LaunchedEffect(state.isLoading) {
		if (!state.isLoading && !initialFocusDone) {
			initialFocusDone = true
			pendingFocus = state.apps.firstOrNull()?.packageName
		}
	}
	var shownResultKey by rememberSaveable { mutableIntStateOf(state.resultKey) }
	LaunchedEffect(state.resultKey, state.isLoading) {
		if (!state.isLoading && state.resultKey != shownResultKey) {
			shownResultKey = state.resultKey
			listState.scrollToItem(0)
		}
	}

	KeepListAtTop(listState, state.apps)

	Column(modifier) {
		Text(
			text = stringResource(R.string.list_apps_header) + if (state.isLoading) "" else " (${state.apps.size})",
			style = MaterialTheme.typography.titleMedium,
			modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 12.dp),
		)
		when {
			state.isLoading -> CenteredMessage(stringResource(R.string.common_loading))
			state.apps.isEmpty() -> CenteredMessage(stringResource(R.string.list_empty))
			else -> LazyColumn(
				state = listState,
				verticalArrangement = Arrangement.spacedBy(4.dp),
				contentPadding = PaddingValues(vertical = TvFocusScaleRoom),
			) {
				items(state.apps, key = { it.packageName }, contentType = { "app" }) { app ->
					val focusRequester = remember { FocusRequester() }
					var focused by remember { mutableStateOf(false) }
					if (app.packageName == pendingFocus) {
						LaunchedEffect(Unit) {
							// Keep it for a moment - while the screen transition runs, focus can be taken away.
							repeat(FOCUS_RETRY_FRAMES) {
								withFrameNanos { }
								if (!focused) runCatching { focusRequester.requestFocus() }
							}
							pendingFocus = null
						}
					}
					TvAppRow(
						app = app,
						onClick = {
							pendingFocus = app.packageName
							onAppClick(app.packageName)
						},
						modifier = Modifier
							.animateItem()
							.focusRequester(focusRequester)
							.onFocusChanged { focused = it.isFocused },
					)
				}
			}
		}
	}
}

@Composable
private fun TvAppRow(app: AppEntry, onClick: () -> Unit, modifier: Modifier = Modifier) {
	ListItem(
		selected = false,
		onClick = onClick,
		modifier = modifier,
		leadingContent = { AppIcon(app.packageName, size = 48.dp, version = app.lastUpdateTime) },
		headlineContent = { Text(app.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
		supportingContent = { Text(app.packageName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
		trailingContent = {
			Text(
				text = Formatters.fullDate(app.lastUpdateTime),
				style = MaterialTheme.typography.labelSmall,
			)
		},
	)
}

@Composable
private fun CenteredMessage(text: String) {
	Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text(text, style = MaterialTheme.typography.bodyLarge)
	}
}
