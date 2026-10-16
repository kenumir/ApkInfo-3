package com.wt.apkinfo.core.ui.list

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.filter.AppListFilter
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.policy.ContentPolicy
import com.wt.apkinfo.core.domain.repository.FilterSettingsRepository
import com.wt.apkinfo.core.domain.repository.InstalledAppsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class AppListUiState(
	val isLoading: Boolean = true,
	val apps: List<AppEntry> = emptyList(),
	val filters: List<FilterUi> = emptyList(),
	/** Changes whenever a different filter or query produced [apps] (not on package changes). */
	val resultKey: Int = 0,
)

@HiltViewModel
class AppListViewModel internal constructor(
	installedAppsRepository: InstalledAppsRepository,
	private val filterSettings: FilterSettingsRepository,
	contentPolicy: ContentPolicy,
	private val listFilter: AppListFilter,
	computeDispatcher: CoroutineDispatcher,
) : ViewModel() {

	@Inject
	constructor(
		installedAppsRepository: InstalledAppsRepository,
		filterSettings: FilterSettingsRepository,
		contentPolicy: ContentPolicy,
	) : this(installedAppsRepository, filterSettings, contentPolicy, AppListFilter(), Dispatchers.Default)

	private val _query = MutableStateFlow("")
	val query: StateFlow<String> = _query.asStateFlow()

	/**
	 * Last known list (`null` only before the first load). Kept across UI stop/start, so coming back
	 * to the app shows the list right away and refreshes it in place instead of showing the loader.
	 */
	private val installedApps: StateFlow<List<AppEntry>?> = installedAppsRepository.installedApps
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

	val uiState: StateFlow<AppListUiState> = combine(installedApps, filterSettings.filters, _query) { apps, filters, query ->
		AppListUiState(
			isLoading = apps == null,
			apps = when {
				apps == null || !contentPolicy.isListingAllowed() -> emptyList()
				else -> listFilter.apply(apps, filters, query)
			},
			filters = filters.toFilterUi(),
			resultKey = (filters to query).hashCode(),
		)
	}
		.flowOn(computeDispatcher)
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = AppListUiState(filters = filterSettings.filters.value.toFilterUi()),
		)

	fun onQueryChange(query: String) {
		_query.value = query
	}

	fun onFilterChoice(choice: FilterChoice) = filterSettings.updateFilters(choice::applyTo)
}
