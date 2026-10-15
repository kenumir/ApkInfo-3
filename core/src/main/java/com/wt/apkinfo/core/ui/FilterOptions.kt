package com.wt.apkinfo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.model.AppFilters
import com.wt.apkinfo.core.model.AppTypeFilter
import com.wt.apkinfo.core.model.InstallerFilter
import com.wt.apkinfo.core.model.SortOrder

@Immutable
data class FilterOptionUi(val label: String, val selected: Boolean)

/** Label shown on the filter chip, e.g. "Sort: Name". */
@Composable
fun filterChipLabel(kind: FilterKind, filters: AppFilters): String {
	val value = filterOptions(kind, filters).firstOrNull { it.selected }?.label.orEmpty()
	return stringResource(R.string.filter_placeholder, stringResource(kind.titleRes), value)
}

/** Options of the given filter; select one with [AppListViewModel.selectFilterOption] by its index. */
@Composable
fun filterOptions(kind: FilterKind, filters: AppFilters): List<FilterOptionUi> = when (kind) {
	FilterKind.SORT -> SortOrder.entries.map {
		FilterOptionUi(stringResource(it.labelRes), it == filters.sortOrder)
	}
	FilterKind.TYPE -> AppTypeFilter.entries.map {
		FilterOptionUi(stringResource(it.labelRes), it == filters.type)
	}
	FilterKind.INSTALLER -> InstallerFilter.entries.map {
		FilterOptionUi(stringResource(it.labelRes), it == filters.installer)
	}
	FilterKind.TARGET_SDK -> AppFilters.TARGET_SDK_OPTIONS.map {
		FilterOptionUi(it?.toString() ?: stringResource(R.string.filter_target_sdk_all), it == filters.targetSdk)
	}
}

fun AppListViewModel.selectFilterOption(kind: FilterKind, index: Int) {
	when (kind) {
		FilterKind.SORT -> setSortOrder(SortOrder.entries[index])
		FilterKind.TYPE -> setTypeFilter(AppTypeFilter.entries[index])
		FilterKind.INSTALLER -> setInstallerFilter(InstallerFilter.entries[index])
		FilterKind.TARGET_SDK -> setTargetSdkFilter(AppFilters.TARGET_SDK_OPTIONS[index])
	}
}
