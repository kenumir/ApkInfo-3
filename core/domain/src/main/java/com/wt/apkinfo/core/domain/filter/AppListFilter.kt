package com.wt.apkinfo.core.domain.filter

import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppType
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.InstallerType
import com.wt.apkinfo.core.domain.model.SortOrder
import java.text.Collator
import java.util.Locale

/** Pure filtering and sorting of the application list. */
class AppListFilter(private val locale: () -> Locale = { Locale.getDefault() }) {

	fun apply(apps: List<AppEntry>, filters: AppFilters, query: String): List<AppEntry> {
		val currentLocale = locale()
		val needle = query.trim().lowercase(currentLocale)
		val filtered = apps.filter { app ->
			matchesType(app.type, filters.type) &&
				matchesInstaller(app.installer, filters.installer) &&
				(filters.targetSdk == null || app.targetSdk == filters.targetSdk) &&
				(needle.isEmpty() ||
					app.packageName.lowercase(currentLocale).contains(needle) ||
					app.name.lowercase(currentLocale).contains(needle))
		}
		return filtered.sortedWith(comparator(filters.sortOrder, currentLocale))
	}

	private fun matchesType(type: AppType, filter: AppTypeFilter): Boolean = when (filter) {
		AppTypeFilter.ALL -> true
		AppTypeFilter.USER -> type == AppType.USER
		AppTypeFilter.DEBUG -> type == AppType.DEBUG
		AppTypeFilter.SYSTEM -> type == AppType.SYSTEM
	}

	private fun matchesInstaller(installer: InstallerType, filter: InstallerFilter): Boolean = when (filter) {
		InstallerFilter.ALL -> true
		InstallerFilter.PLAY_STORE -> installer == InstallerType.PLAY_STORE
		InstallerFilter.APP_GALLERY -> installer == InstallerType.APP_GALLERY
		InstallerFilter.EMPTY -> installer == InstallerType.NONE
	}

	private fun comparator(order: SortOrder, locale: Locale): Comparator<AppEntry> = when (order) {
		SortOrder.NAME -> {
			val collator = Collator.getInstance(locale).apply { strength = Collator.SECONDARY }
			compareBy<AppEntry, String>(collator) { it.name }.thenBy { it.packageName }
		}
		SortOrder.PACKAGE -> compareBy { it.packageName }
		SortOrder.DATE -> compareByDescending<AppEntry> { it.lastUpdateTime }.thenBy { it.packageName }
	}
}
