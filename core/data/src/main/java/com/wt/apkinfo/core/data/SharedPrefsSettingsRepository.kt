package com.wt.apkinfo.core.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.SortOrder
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.domain.repository.FilterSettingsRepository
import com.wt.apkinfo.core.domain.repository.ThemeSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Settings stored in the same SharedPreferences file and with the same keys as v2,
 * so user choices survive the update to v3.
 */
class SharedPrefsSettingsRepository(context: Context) : FilterSettingsRepository, ThemeSettingsRepository {

	private val prefs: SharedPreferences =
		context.getSharedPreferences("com.wt.apkinfo.preferences", Context.MODE_PRIVATE)

	private val _filters = MutableStateFlow(readFilters())
	override val filters: StateFlow<AppFilters> = _filters.asStateFlow()

	private val _themeMode = MutableStateFlow(
		ThemeMode.entries.getOrElse(prefs.getInt(KEY_THEME, 0)) { ThemeMode.SYSTEM }
	)
	override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

	override fun updateFilters(transform: (AppFilters) -> AppFilters) {
		_filters.update(transform)
		writeFilters(_filters.value)
	}

	override fun setThemeMode(mode: ThemeMode) {
		_themeMode.value = mode
		prefs.edit { putInt(KEY_THEME, mode.ordinal) }
	}

	private fun readFilters() = AppFilters(
		sortOrder = when (prefs.getInt(KEY_SORT, 0)) {
			1 -> SortOrder.DATE
			2 -> SortOrder.PACKAGE
			else -> SortOrder.NAME
		},
		type = enumOrDefault(prefs.getString(KEY_TYPE, null), AppTypeFilter.ALL),
		installer = enumOrDefault(prefs.getString(KEY_INSTALLER, null), InstallerFilter.ALL),
		targetSdk = prefs.getString(KEY_TARGET_SDK, null)
			?.removePrefix(TARGET_SDK_PREFIX)
			?.toIntOrNull()
			?.takeIf { it in AppFilters.TARGET_SDK_OPTIONS },
	)

	private fun writeFilters(filters: AppFilters) = prefs.edit {
		putInt(
			KEY_SORT,
			when (filters.sortOrder) {
				SortOrder.NAME -> 0
				SortOrder.DATE -> 1
				SortOrder.PACKAGE -> 2
			}
		)
		putString(KEY_TYPE, filters.type.name)
		putString(KEY_INSTALLER, filters.installer.name)
		putString(KEY_TARGET_SDK, filters.targetSdk?.let { "$TARGET_SDK_PREFIX$it" } ?: "ALL")
	}

	private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
		enumValues<T>().firstOrNull { it.name == name } ?: default

	private companion object {
		const val KEY_SORT = "sort_order"
		const val KEY_TYPE = "filter_app_type"
		const val KEY_INSTALLER = "filter_installer"
		const val KEY_TARGET_SDK = "filter_target_sdk"
		const val KEY_THEME = "app_theme"
		const val TARGET_SDK_PREFIX = "API_"
	}
}
