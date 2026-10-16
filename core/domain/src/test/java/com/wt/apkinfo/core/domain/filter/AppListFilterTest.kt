package com.wt.apkinfo.core.domain.filter

import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppType
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.InstallerType
import com.wt.apkinfo.core.domain.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppListFilterTest {

	private val filter = AppListFilter { Locale.ENGLISH }

	private val chrome = app("com.android.chrome", "Chrome", 300, AppType.SYSTEM, InstallerType.PLAY_STORE, 35)
	private val calc = app("com.google.android.calculator", "calculator", 100, AppType.USER, InstallerType.PLAY_STORE, 36)
	private val debug = app("com.example.debug", "Apk Debug", 200, AppType.DEBUG, InstallerType.NONE, 37)
	private val service = app("com.example.service", "Service", 50, AppType.OTHER, InstallerType.OTHER, 34)
	private val all = listOf(chrome, calc, debug, service)

	@Test
	fun `sorts by name case insensitive by default`() {
		val result = filter.apply(all, AppFilters(), "")
		assertEquals(listOf(debug, calc, chrome, service), result)
	}

	@Test
	fun `sorts by date newest first`() {
		val result = filter.apply(all, AppFilters(sortOrder = SortOrder.DATE), "")
		assertEquals(listOf(chrome, debug, calc, service), result)
	}

	@Test
	fun `sorts by package`() {
		val result = filter.apply(all, AppFilters(sortOrder = SortOrder.PACKAGE), "")
		assertEquals(listOf(chrome, debug, service, calc), result)
	}

	@Test
	fun `filters by type`() {
		assertEquals(listOf(calc), filter.apply(all, AppFilters(type = AppTypeFilter.USER), ""))
		assertEquals(listOf(chrome), filter.apply(all, AppFilters(type = AppTypeFilter.SYSTEM), ""))
		assertEquals(listOf(debug), filter.apply(all, AppFilters(type = AppTypeFilter.DEBUG), ""))
	}

	@Test
	fun `filters by installer`() {
		assertEquals(listOf(calc, chrome), filter.apply(all, AppFilters(installer = InstallerFilter.PLAY_STORE), ""))
		assertEquals(listOf(debug), filter.apply(all, AppFilters(installer = InstallerFilter.EMPTY), ""))
		assertEquals(emptyList<AppEntry>(), filter.apply(all, AppFilters(installer = InstallerFilter.APP_GALLERY), ""))
	}

	@Test
	fun `filters by target sdk`() {
		assertEquals(listOf(calc), filter.apply(all, AppFilters(targetSdk = 36), ""))
	}

	@Test
	fun `searches name and package ignoring case`() {
		assertEquals(listOf(chrome), filter.apply(all, AppFilters(), "CHROME"))
		assertEquals(listOf(calc), filter.apply(all, AppFilters(), "google.android"))
		assertEquals(listOf(debug, service), filter.apply(all, AppFilters(), " example "))
	}

	@Test
	fun `combines filters and query`() {
		val result = filter.apply(all, AppFilters(type = AppTypeFilter.USER, installer = InstallerFilter.PLAY_STORE), "calc")
		assertEquals(listOf(calc), result)
	}

	private fun app(pkg: String, name: String, date: Long, type: AppType, installer: InstallerType, sdk: Int) =
		AppEntry(pkg, name, date, type, installer, sdk)
}
