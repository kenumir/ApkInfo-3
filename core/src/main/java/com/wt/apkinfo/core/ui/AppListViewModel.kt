package com.wt.apkinfo.core.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.AppListFilter
import com.wt.apkinfo.core.domain.AppsRepository
import com.wt.apkinfo.core.domain.ContentPolicy
import com.wt.apkinfo.core.domain.SettingsRepository
import com.wt.apkinfo.core.model.AppEntry
import com.wt.apkinfo.core.model.AppFilters
import com.wt.apkinfo.core.model.AppTypeFilter
import com.wt.apkinfo.core.model.InstallerFilter
import com.wt.apkinfo.core.model.SortOrder
import com.wt.apkinfo.core.model.ThemeMode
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
import java.util.Locale

@Immutable
data class AppListUiState(
	val isLoading: Boolean = true,
	val apps: List<AppEntry> = emptyList(),
	/** Filters and query that produced [apps]. */
	val filters: AppFilters = AppFilters(),
	val query: String = "",
)

class AppListViewModel(
	appsRepository: AppsRepository,
	private val settings: SettingsRepository,
	contentPolicy: ContentPolicy,
	private val listFilter: AppListFilter = AppListFilter(),
	computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

	private val _query = MutableStateFlow("")
	val query: StateFlow<String> = _query.asStateFlow()

	val themeMode: StateFlow<ThemeMode> = settings.themeMode

	private val listingAllowed = contentPolicy.isListingAllowed(Locale.getDefault())

	val uiState: StateFlow<AppListUiState> = combine(
		appsRepository.installedApps.map<List<AppEntry>, List<AppEntry>?> { it }.onStart { emit(null) },
		settings.filters,
		_query,
	) { apps, filters, query ->
		when {
			apps == null -> AppListUiState(isLoading = true, filters = filters, query = query)
			!listingAllowed -> AppListUiState(isLoading = false, filters = filters, query = query)
			else -> AppListUiState(
				isLoading = false,
				apps = listFilter.apply(apps, filters, query),
				filters = filters,
				query = query,
			)
		}
	}
		.flowOn(computeDispatcher)
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppListUiState(filters = settings.filters.value))

	fun onQueryChange(query: String) {
		_query.value = query
	}

	fun setSortOrder(order: SortOrder) = settings.updateFilters { it.copy(sortOrder = order) }

	fun setTypeFilter(type: AppTypeFilter) = settings.updateFilters { it.copy(type = type) }

	fun setInstallerFilter(installer: InstallerFilter) = settings.updateFilters { it.copy(installer = installer) }

	fun setTargetSdkFilter(targetSdk: Int?) = settings.updateFilters { it.copy(targetSdk = targetSdk) }

	fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)
}
