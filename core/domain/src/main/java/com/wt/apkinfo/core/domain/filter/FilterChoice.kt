package com.wt.apkinfo.core.domain.filter

import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.SortOrder

/**
 * One selectable option of a list filter. Each option knows how to apply itself,
 * so the code presenting filters never maps positions or uses `when` over filter kinds.
 */
sealed interface FilterChoice {
	fun applyTo(filters: AppFilters): AppFilters
	fun isSelectedIn(filters: AppFilters): Boolean

	data class Sort(val order: SortOrder) : FilterChoice {
		override fun applyTo(filters: AppFilters) = filters.copy(sortOrder = order)
		override fun isSelectedIn(filters: AppFilters) = filters.sortOrder == order
	}

	data class Type(val type: AppTypeFilter) : FilterChoice {
		override fun applyTo(filters: AppFilters) = filters.copy(type = type)
		override fun isSelectedIn(filters: AppFilters) = filters.type == type
	}

	data class Installer(val installer: InstallerFilter) : FilterChoice {
		override fun applyTo(filters: AppFilters) = filters.copy(installer = installer)
		override fun isSelectedIn(filters: AppFilters) = filters.installer == installer
	}

	/** @param sdk `null` - all target SDK versions. */
	data class TargetSdk(val sdk: Int?) : FilterChoice {
		override fun applyTo(filters: AppFilters) = filters.copy(targetSdk = sdk)
		override fun isSelectedIn(filters: AppFilters) = filters.targetSdk == sdk
	}
}

/** Filters shown on the list, in display order, each with its options. */
enum class FilterKind(val choices: List<FilterChoice>) {
	SORT(SortOrder.entries.map(FilterChoice::Sort)),
	TYPE(AppTypeFilter.entries.map(FilterChoice::Type)),
	INSTALLER(InstallerFilter.entries.map(FilterChoice::Installer)),
	TARGET_SDK(AppFilters.TARGET_SDK_OPTIONS.map(FilterChoice::TargetSdk));

	fun selectedChoice(filters: AppFilters): FilterChoice =
		choices.firstOrNull { it.isSelectedIn(filters) } ?: choices.first()
}
