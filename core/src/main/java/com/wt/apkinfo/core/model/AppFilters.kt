package com.wt.apkinfo.core.model

import androidx.compose.runtime.Immutable

/**
 * Enum constant names are persisted in preferences (compatible with v2) - do not rename.
 */
enum class AppTypeFilter { ALL, USER, DEBUG, SYSTEM }

/**
 * Enum constant names are persisted in preferences (compatible with v2) - do not rename.
 */
enum class InstallerFilter { ALL, PLAY_STORE, APP_GALLERY, EMPTY }

enum class SortOrder { NAME, DATE, PACKAGE }

@Immutable
data class AppFilters(
	val sortOrder: SortOrder = SortOrder.NAME,
	val type: AppTypeFilter = AppTypeFilter.ALL,
	val installer: InstallerFilter = InstallerFilter.ALL,
	/** `null` means all target SDK versions. */
	val targetSdk: Int? = null,
) {
	companion object {
		/** Target SDK values offered in the filter (newest first). */
		val TARGET_SDK_OPTIONS: List<Int?> = listOf(null, 37, 36, 35, 34, 33)
	}
}
