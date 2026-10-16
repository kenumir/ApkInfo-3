package com.wt.apkinfo.core.ui.list

import com.wt.apkinfo.core.domain.filter.AppListFilter
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.domain.filter.FilterKind
import com.wt.apkinfo.core.domain.model.AppType
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.SortOrder
import com.wt.apkinfo.core.ui.FakeInstalledAppsRepository
import com.wt.apkinfo.core.ui.FakeSettingsRepository
import com.wt.apkinfo.core.ui.MainDispatcherRule
import com.wt.apkinfo.core.ui.appEntry
import com.wt.apkinfo.core.ui.collectInBackground
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class AppListViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val apps = FakeInstalledAppsRepository()
	private val settings = FakeSettingsRepository()

	private fun viewModel(listingAllowed: Boolean = true) = AppListViewModel(
		installedAppsRepository = apps,
		filterSettings = settings,
		contentPolicy = { listingAllowed },
		listFilter = AppListFilter { Locale.ENGLISH },
		computeDispatcher = mainRule.dispatcher,
	)

	@Test
	fun `is loading until the first list arrives`() = runTest {
		val vm = viewModel()
		collectInBackground(vm.uiState)
		assertTrue(vm.uiState.value.isLoading)

		apps.emit(listOf(appEntry("b.app", "B"), appEntry("a.app", "A")))

		val state = vm.uiState.value
		assertFalse(state.isLoading)
		assertEquals(listOf("a.app", "b.app"), state.apps.map { it.packageName })
	}

	@Test
	fun `query filters the list and changes the result key`() = runTest {
		val vm = viewModel()
		collectInBackground(vm.uiState)
		apps.emit(listOf(appEntry("com.chrome", "Chrome"), appEntry("com.maps", "Maps")))
		val keyBefore = vm.uiState.value.resultKey

		vm.onQueryChange("map")

		assertEquals("map", vm.query.value)
		assertEquals(listOf("com.maps"), vm.uiState.value.apps.map { it.packageName })
		assertNotEquals(keyBefore, vm.uiState.value.resultKey)
	}

	@Test
	fun `package changes keep the result key`() = runTest {
		val vm = viewModel()
		collectInBackground(vm.uiState)
		apps.emit(listOf(appEntry("a")))
		val key = vm.uiState.value.resultKey

		apps.emit(listOf(appEntry("a"), appEntry("b")))

		assertEquals(key, vm.uiState.value.resultKey)
		assertEquals(2, vm.uiState.value.apps.size)
	}

	@Test
	fun `filter choice is stored in settings and applied`() = runTest {
		val vm = viewModel()
		collectInBackground(vm.uiState)
		apps.emit(listOf(appEntry("user"), appEntry("system", type = AppType.SYSTEM)))

		vm.onFilterChoice(FilterChoice.Type(AppTypeFilter.SYSTEM))

		assertEquals(AppTypeFilter.SYSTEM, settings.filters.value.type)
		assertEquals(listOf("system"), vm.uiState.value.apps.map { it.packageName })
	}

	@Test
	fun `exposes one filter per kind with the selected option marked`() = runTest {
		settings.updateFilters { it.copy(sortOrder = SortOrder.DATE) }
		val vm = viewModel()
		collectInBackground(vm.uiState)

		val filters = vm.uiState.value.filters
		assertEquals(FilterKind.entries, filters.map { it.kind })
		val sort = filters.first { it.kind == FilterKind.SORT }
		assertEquals(FilterChoice.Sort(SortOrder.DATE), sort.selected.choice)
		assertEquals(1, sort.options.count { it.selected })
	}

	@Test
	fun `blocked locale shows an empty list`() = runTest {
		val vm = viewModel(listingAllowed = false)
		collectInBackground(vm.uiState)
		apps.emit(listOf(appEntry("a")))

		assertFalse(vm.uiState.value.isLoading)
		assertTrue(vm.uiState.value.apps.isEmpty())
	}
}
