package com.wt.apkinfo.tv.ui.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.icons.AppIcon
import com.wt.apkinfo.core.model.AppEntry
import com.wt.apkinfo.core.ui.AppListUiState
import com.wt.apkinfo.core.ui.AppListViewModel
import com.wt.apkinfo.core.ui.FilterKind
import com.wt.apkinfo.core.ui.Formatters
import com.wt.apkinfo.core.ui.filterOptions
import com.wt.apkinfo.core.ui.selectFilterOption
import com.wt.apkinfo.tv.ui.common.TvScreenPadding
import com.wt.apkinfo.tv.ui.common.TvSectionLabel

private const val FOCUS_RETRY_FRAMES = 30

/**
 * TV home: filters, search and about in a left column, applications on the right.
 * Everything is reachable with the D-pad; options open in dialogs instead of bottom sheets.
 */
@Composable
fun TvAppListScreen(onAppClick: (String) -> Unit) {
	val container = LocalAppContainer.current
	val viewModel: AppListViewModel = viewModel(factory = container.appListViewModelFactory())
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	val query by viewModel.query.collectAsStateWithLifecycle()

	var openFilter by rememberSaveable { mutableStateOf<FilterKind?>(null) }
	var showSearch by rememberSaveable { mutableStateOf(false) }
	var showAbout by rememberSaveable { mutableStateOf(false) }

	Row(
		Modifier
			.fillMaxSize()
			.padding(TvScreenPadding)
	) {
		SidePanel(
			state = state,
			query = query,
			onSearchClick = { showSearch = true },
			onFilterClick = { openFilter = it },
			onAboutClick = { showAbout = true },
			modifier = Modifier.width(280.dp),
		)
		Spacer(Modifier.width(24.dp))
		AppsColumn(state = state, onAppClick = onAppClick, modifier = Modifier.weight(1f))
	}

	openFilter?.let { kind ->
		TvFilterDialog(
			title = stringResource(kind.titleRes),
			options = filterOptions(kind, state.filters),
			onSelect = { index ->
				viewModel.selectFilterOption(kind, index)
				openFilter = null
			},
			onDismiss = { openFilter = null },
		)
	}
	if (showSearch) {
		TvSearchDialog(
			query = query,
			onQueryChange = viewModel::onQueryChange,
			onDismiss = { showSearch = false },
		)
	}
	if (showAbout) {
		TvAboutDialog(versionName = container.config.versionName, onDismiss = { showAbout = false })
	}
}

@Composable
private fun SidePanel(
	state: AppListUiState,
	query: String,
	onSearchClick: () -> Unit,
	onFilterClick: (FilterKind) -> Unit,
	onAboutClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
						text = query.ifEmpty { stringResource(R.string.search_apps) },
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
					)
				},
			)
		}
		item { TvSectionLabel(stringResource(R.string.filters_and_sort)) }
		items(FilterKind.entries) { kind ->
			val value = filterOptions(kind, state.filters).firstOrNull { it.selected }?.label.orEmpty()
			ListItem(
				selected = false,
				onClick = { onFilterClick(kind) },
				overlineContent = { Text(stringResource(kind.titleRes)) },
				headlineContent = { Text(value, maxLines = 1) },
				trailingContent = { Icon(painterResource(R.drawable.ic_arrow_drop_down_24), contentDescription = null) },
			)
		}
		item { Spacer(Modifier.height(16.dp)) }
		item {
			ListItem(
				selected = false,
				onClick = onAboutClick,
				leadingContent = { Icon(painterResource(R.drawable.ic_info_outline_action), contentDescription = null) },
				headlineContent = { Text(stringResource(R.string.about)) },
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
	val resultKey = (state.filters to state.query).hashCode()
	var shownResultKey by rememberSaveable { mutableStateOf(resultKey) }
	LaunchedEffect(resultKey, state.isLoading) {
		if (!state.isLoading && resultKey != shownResultKey) {
			shownResultKey = resultKey
			listState.scrollToItem(0)
		}
	}

	Column(modifier) {
		Text(
			text = stringResource(R.string.applications) + if (state.isLoading) "" else " (${state.apps.size})",
			style = MaterialTheme.typography.titleMedium,
			modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 12.dp),
		)
		when {
			state.isLoading -> CenteredMessage(stringResource(R.string.loading))
			state.apps.isEmpty() -> CenteredMessage(stringResource(R.string.no_results))
			else -> LazyColumn(
				state = listState,
				verticalArrangement = Arrangement.spacedBy(4.dp),
				contentPadding = PaddingValues(vertical = 4.dp),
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
	Box(Modifier.fillMaxWidth().padding(top = 96.dp), contentAlignment = Alignment.Center) {
		Text(text, style = MaterialTheme.typography.bodyLarge)
	}
}
