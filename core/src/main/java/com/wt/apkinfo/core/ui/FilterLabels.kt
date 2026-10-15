package com.wt.apkinfo.core.ui

import androidx.annotation.StringRes
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.model.AppTypeFilter
import com.wt.apkinfo.core.model.DetailSection
import com.wt.apkinfo.core.model.InstallerFilter
import com.wt.apkinfo.core.model.SortOrder
import com.wt.apkinfo.core.model.ThemeMode

/** Kinds of list filters shown as chips / buttons. */
enum class FilterKind(@param:StringRes val titleRes: Int) {
	SORT(R.string.sort),
	TYPE(R.string.type),
	INSTALLER(R.string.installer),
	TARGET_SDK(R.string.filter_target_sdk),
}

@get:StringRes
val SortOrder.labelRes: Int
	get() = when (this) {
		SortOrder.NAME -> R.string.sort_name
		SortOrder.DATE -> R.string.sort_date
		SortOrder.PACKAGE -> R.string.sort_package
	}

@get:StringRes
val AppTypeFilter.labelRes: Int
	get() = when (this) {
		AppTypeFilter.ALL -> R.string.type_all
		AppTypeFilter.USER -> R.string.type_user
		AppTypeFilter.DEBUG -> R.string.type_debug
		AppTypeFilter.SYSTEM -> R.string.type_system
	}

@get:StringRes
val InstallerFilter.labelRes: Int
	get() = when (this) {
		InstallerFilter.ALL -> R.string.installer_all
		InstallerFilter.PLAY_STORE -> R.string.installer_vending
		InstallerFilter.APP_GALLERY -> R.string.installer_huawei
		InstallerFilter.EMPTY -> R.string.installer_empty
	}

@get:StringRes
val ThemeMode.labelRes: Int
	get() = when (this) {
		ThemeMode.SYSTEM -> R.string.app_theme_auto
		ThemeMode.LIGHT -> R.string.app_theme_light
		ThemeMode.DARK -> R.string.app_theme_dark
	}

/** Title with a `%d` placeholder for the number of items (except [DetailSection.OTHER_PROPERTIES]). */
@get:StringRes
val DetailSection.titleRes: Int
	get() = when (this) {
		DetailSection.METADATA -> R.string.details_metadata
		DetailSection.PERMISSIONS -> R.string.details_permissions
		DetailSection.ACTIVITIES -> R.string.details_activities
		DetailSection.SERVICES -> R.string.details_services
		DetailSection.PROVIDERS -> R.string.details_providers
		DetailSection.RECEIVERS -> R.string.details_receivers
		DetailSection.OTHER_PROPERTIES -> R.string.details_other_properties
	}
