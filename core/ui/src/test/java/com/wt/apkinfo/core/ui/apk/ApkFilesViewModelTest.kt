package com.wt.apkinfo.core.ui.apk

import com.wt.apkinfo.core.domain.model.ApkFile
import com.wt.apkinfo.core.ui.FakeApkFilesRepository
import com.wt.apkinfo.core.ui.FakeCrashReporter
import com.wt.apkinfo.core.ui.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.IOException

class ApkFilesViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val crashReporter = FakeCrashReporter()
	private val files = listOf(ApkFile("base.apk", "/data/app/base.apk", 100))

	@Test
	fun `loads apk files`() {
		val vm = ApkFilesViewModel("com.example", FakeApkFilesRepository(files), crashReporter)
		assertFalse(vm.uiState.value.isLoading)
		assertEquals(files, vm.uiState.value.files)
	}

	@Test
	fun `archive is exposed once and consumed`() {
		val archive = File("x.zip")
		val vm = ApkFilesViewModel("com.example", FakeApkFilesRepository(files, Result.success(archive)), crashReporter)

		vm.createArchive()
		assertEquals(archive, vm.uiState.value.archive)
		assertFalse(vm.uiState.value.isArchiving)

		vm.onArchiveShared()
		assertNull(vm.uiState.value.archive)
	}

	@Test
	fun `archive failure is reported and shown once`() {
		val vm = ApkFilesViewModel(
			"com.example",
			FakeApkFilesRepository(files, Result.failure(IOException("disk full"))),
			crashReporter,
		)

		vm.createArchive()
		assertEquals("disk full", vm.uiState.value.error)
		assertEquals(1, crashReporter.exceptions.size)

		vm.onErrorShown()
		assertNull(vm.uiState.value.error)
	}
}
