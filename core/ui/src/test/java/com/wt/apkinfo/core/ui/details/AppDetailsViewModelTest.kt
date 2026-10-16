package com.wt.apkinfo.core.ui.details

import com.wt.apkinfo.core.ui.FakeAppDetailsRepository
import com.wt.apkinfo.core.ui.MainDispatcherRule
import com.wt.apkinfo.core.ui.appDetails
import com.wt.apkinfo.core.ui.collectInBackground
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppDetailsViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeAppDetailsRepository()

	@Test
	fun `loads details of the requested package`() = runTest {
		val vm = AppDetailsViewModel("com.example", repository, AppDetailsUiMapper { "date" })
		collectInBackground(vm.uiState)
		assertEquals(AppDetailsUiState.Loading, vm.uiState.value)

		repository.emit(appDetails())

		assertEquals("com.example", repository.requestedPackage)
		val state = vm.uiState.value
		assertTrue(state is AppDetailsUiState.Success)
		assertEquals("Example", (state as AppDetailsUiState.Success).details.name)
	}

	@Test
	fun `missing package ends in NotFound`() = runTest {
		val vm = AppDetailsViewModel("com.example", repository)
		collectInBackground(vm.uiState)

		repository.emit(appDetails())
		repository.emit(null)

		assertEquals(AppDetailsUiState.NotFound, vm.uiState.value)
	}
}
