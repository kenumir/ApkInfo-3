package com.wt.apkinfo.core.data

import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.SortOrder
import com.wt.apkinfo.core.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

/** The keys and values below are what v2 wrote - changing them would reset users' settings. */
class SharedPrefsSettingsRepositoryTest {

	@Test
	fun `reads settings written by v2`() {
		val prefs = FakeSharedPreferences(
			mapOf(
				"sort_order" to 1,
				"filter_app_type" to "SYSTEM",
				"filter_installer" to "PLAY_STORE",
				"filter_target_sdk" to "API_34",
				"app_theme" to 2,
			)
		)
		val repository = SharedPrefsSettingsRepository(prefs)

		assertEquals(AppFilters(SortOrder.DATE, AppTypeFilter.SYSTEM, InstallerFilter.PLAY_STORE, 34), repository.filters.value)
		assertEquals(ThemeMode.DARK, repository.themeMode.value)
	}

	@Test
	fun `unknown or missing values fall back to defaults`() {
		val prefs = FakeSharedPreferences(
			mapOf("sort_order" to 9, "filter_app_type" to "BOGUS", "filter_target_sdk" to "API_12", "app_theme" to 7)
		)
		val repository = SharedPrefsSettingsRepository(prefs)

		assertEquals(AppFilters(), repository.filters.value)
		assertEquals(ThemeMode.SYSTEM, repository.themeMode.value)
	}

	@Test
	fun `writes values in the v2 format and reads them back`() {
		val prefs = FakeSharedPreferences()
		val repository = SharedPrefsSettingsRepository(prefs)

		repository.updateFilters { AppFilters(SortOrder.PACKAGE, AppTypeFilter.USER, InstallerFilter.EMPTY, 35) }
		repository.setThemeMode(ThemeMode.LIGHT)

		assertEquals(
			mapOf(
				"sort_order" to 2,
				"filter_app_type" to "USER",
				"filter_installer" to "EMPTY",
				"filter_target_sdk" to "API_35",
				"app_theme" to 1,
			),
			prefs.values,
		)
		val reopened = SharedPrefsSettingsRepository(prefs)
		assertEquals(repository.filters.value, reopened.filters.value)
		assertEquals(ThemeMode.LIGHT, reopened.themeMode.value)

		repository.updateFilters { it.copy(targetSdk = null) }
		assertEquals("ALL", prefs.values["filter_target_sdk"])
	}
}
