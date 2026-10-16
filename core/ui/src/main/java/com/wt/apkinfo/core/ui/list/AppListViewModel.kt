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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

@Immutable
data class AppListUiState(
	val isLoading: Boolean = true,
	val apps: List<AppEntry> = emptyList(),
	val filters: List<FilterUi> = emptyList(),
	/** Changes whenever a different filter or query produced [apps] (not on package changes). */
	val resultKey: Int = 0,
)

class AppListViewModel(
	installedAppsRepository: InstalledAppsRepository,
	private val filterSettings: FilterSettingsRepository,
	contentPolicy: ContentPolicy,
	private val listFilter: AppListFilter = AppListFilter(),
	computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

	private val _query = MutableStateFlow("")
	val query: StateFlow<String> = _query.asStateFlow()

	val uiState: StateFlow<AppListUiState> = combine(
		installedAppsRepository.installedApps
			.map<List<AppEntry>, List<AppEntry>?> { it }
			.onStart { emit(null) },
		filterSettings.filters,
		_query,
	) { apps, filters, query ->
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
