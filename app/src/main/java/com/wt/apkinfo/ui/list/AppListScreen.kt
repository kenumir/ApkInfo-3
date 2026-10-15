package com.wt.apkinfo.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.icons.AppIcon
import com.wt.apkinfo.core.model.AppEntry
import com.wt.apkinfo.core.model.AppFilters
import com.wt.apkinfo.core.ui.AppListUiState
import com.wt.apkinfo.core.ui.AppListViewModel
import com.wt.apkinfo.core.ui.FilterKind
import com.wt.apkinfo.core.ui.Formatters
import com.wt.apkinfo.core.ui.filterChipLabel
import com.wt.apkinfo.core.ui.filterOptions
import com.wt.apkinfo.core.ui.selectFilterOption
import com.wt.apkinfo.ui.theme.LocalExtraColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(onAppClick: (String) -> Unit) {
	val container = LocalAppContainer.current
	val viewModel: AppListViewModel = viewModel(factory = container.appListViewModelFactory())
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	val query by viewModel.query.collectAsStateWithLifecycle()
	val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

	var searchActive by rememberSaveable { mutableStateOf(query.isNotEmpty()) }
	var openFilter by rememberSaveable { mutableStateOf<FilterKind?>(null) }
	var showThemeDialog by rememberSaveable { mutableStateOf(false) }
	var showAboutDialog by rememberSaveable { mutableStateOf(false) }

	val closeSearch = {
		searchActive = false
		viewModel.onQueryChange("")
	}
	BackHandler(enabled = searchActive, onBack = closeSearch)

	val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(canScroll = { !searchActive })
	LaunchedEffect(searchActive) {
		if (searchActive) scrollBehavior.state.heightOffset = 0f
	}

	Scaffold(
		modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
		containerColor = MaterialTheme.colorScheme.background,
		topBar = {
			Column(
				Modifier
					.background(MaterialTheme.colorScheme.background)
					.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
			) {
				CollapsingSearchBar(
					scrollState = scrollBehavior.state,
					active = searchActive,
					query = query,
					onActivate = { searchActive = true },
					onClose = closeSearch,
					onQueryChange = viewModel::onQueryChange,
					onThemeClick = { showThemeDialog = true },
					onAboutClick = { showAboutDialog = true },
				)
				FiltersHeader(filters = state.filters, onFilterClick = { openFilter = it })
			}
		},
	) { padding ->
		AppList(state = state, contentPadding = padding, onAppClick = onAppClick)
	}

	openFilter?.let { kind ->
		FilterBottomSheet(
			title = stringResource(kind.titleRes),
			options = filterOptions(kind, state.filters),
			onSelect = { index ->
				viewModel.selectFilterOption(kind, index)
				openFilter = null
			},
			onDismiss = { openFilter = null },
		)
	}
	if (showThemeDialog) {
		ThemeDialog(
			current = themeMode,
			onSelect = {
				viewModel.setThemeMode(it)
				showThemeDialog = false
			},
			onDismiss = { showThemeDialog = false },
		)
	}
	if (showAboutDialog) {
		AboutDialog(onDismiss = { showAboutDialog = false })
	}
}

@Composable
private fun FiltersHeader(filters: AppFilters, onFilterClick: (FilterKind) -> Unit) {
	Column {
		SectionLabel(stringResource(R.string.filters_and_sort))
		LazyRow(
			contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
			horizontalArrangement = Arrangement.spacedBy(8.dp),
		) {
			items(FilterKind.entries) { kind ->
				FilterChipButton(text = filterChipLabel(kind, filters), onClick = { onFilterClick(kind) })
			}
		}
		SectionLabel(stringResource(R.string.applications))
	}
}

@Composable
private fun SectionLabel(text: String) {
	Text(
		text = text,
		fontSize = 12.sp,
		color = MaterialTheme.colorScheme.onBackground,
		modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
	)
}

@Composable
private fun FilterChipButton(text: String, onClick: () -> Unit) {
	val colors = LocalExtraColors.current
	Surface(
		onClick = onClick,
		shape = CircleShape,
		color = colors.filterChip,
		contentColor = colors.filterChipContent,
	) {
		Row(
			modifier = Modifier
				.heightIn(min = 48.dp)
				.padding(start = 24.dp, end = 16.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(text = text, fontSize = 16.sp, maxLines = 1)
			Spacer(Modifier.width(8.dp))
			Icon(painterResource(R.drawable.ic_arrow_drop_down_24), contentDescription = null)
		}
	}
}

@Composable
private fun AppList(
	state: AppListUiState,
	contentPadding: androidx.compose.foundation.layout.PaddingValues,
	onAppClick: (String) -> Unit,
) {
	val listState = rememberLazyListState()

	// Jump to the top when the result of a new filter or query arrives (not on package changes).
	val resultKey = (state.filters to state.query).hashCode()
	var scrolledForKey by rememberSaveable { mutableIntStateOf(resultKey) }
	LaunchedEffect(resultKey, state.isLoading) {
		if (!state.isLoading && resultKey != scrolledForKey) {
			scrolledForKey = resultKey
			listState.scrollToItem(0)
		}
	}

	LazyColumn(
		state = listState,
		contentPadding = contentPadding,
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
	) {
		when {
			state.isLoading -> item(key = "loader", contentType = "loader") {
				Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
			}
			state.apps.isEmpty() -> item(key = "empty", contentType = "empty") { NoResults() }
			else -> items(state.apps, key = { it.packageName }, contentType = { "app" }) { app ->
				AppRow(app = app, onClick = { onAppClick(app.packageName) })
			}
		}
	}
}

@Composable
private fun AppRow(app: AppEntry, onClick: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 72.dp)
			.clickable(onClick = onClick),
		verticalAlignment = Alignment.CenterVertically,
	) {
		AppIcon(
			packageName = app.packageName,
			size = 56.dp,
			version = app.lastUpdateTime,
			modifier = Modifier.padding(16.dp),
		)
		Column(Modifier.weight(1f).padding(end = 16.dp)) {
			Text(
				text = app.name,
				fontSize = 17.sp,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
				color = MaterialTheme.colorScheme.onSurface,
			)
			Text(
				text = app.packageName,
				fontSize = 14.sp,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(top = 1.dp),
			)
			Text(
				text = Formatters.fullDate(app.lastUpdateTime),
				fontSize = 12.sp,
				maxLines = 1,
				color = LocalExtraColors.current.dateText,
				modifier = Modifier.padding(top = 1.dp),
			)
		}
	}
}

@Composable
private fun NoResults() {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 200.dp)
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center,
	) {
		Icon(
			painter = painterResource(R.drawable.note_search_outline),
			contentDescription = null,
			tint = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(bottom = 8.dp).size(48.dp),
		)
		Text(
			text = stringResource(R.string.no_results),
			fontSize = 16.sp,
			textAlign = TextAlign.Center,
			color = MaterialTheme.colorScheme.onSurface,
		)
	}
}
