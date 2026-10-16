package com.wt.apkinfo.core.ui.settings

import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.model.Market
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.ui.FakeSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSettingsViewModelTest {

	private val settings = FakeSettingsRepository()
	private val vm = AppSettingsViewModel(settings, AppConfig("3.0.0", Market.GOOGLE, isDebug = false, isTv = false))

	@Test
	fun `changes and exposes the theme`() {
		vm.setThemeMode(ThemeMode.DARK)
		assertEquals(ThemeMode.DARK, vm.themeMode.value)
		assertEquals(ThemeMode.DARK, settings.themeMode.value)
	}

	@Test
	fun `offers every theme and the app version`() {
		assertEquals(ThemeMode.entries, vm.themeOptions.map { it.mode })
		assertEquals("3.0.0", vm.about.versionName)
	}
}
