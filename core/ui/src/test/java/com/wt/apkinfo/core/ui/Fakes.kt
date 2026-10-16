package com.wt.apkinfo.core.ui

import com.wt.apkinfo.core.domain.model.ApkFile
import com.wt.apkinfo.core.domain.model.AppDetails
import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppType
import com.wt.apkinfo.core.domain.model.InstallerType
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.repository.ApkFilesRepository
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import com.wt.apkinfo.core.domain.repository.FilterSettingsRepository
import com.wt.apkinfo.core.domain.repository.InstalledAppsRepository
import com.wt.apkinfo.core.domain.repository.ThemeSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.io.File

class FakeInstalledAppsRepository : InstalledAppsRepository {
	private val flow = MutableSharedFlow<List<AppEntry>>(replay = 1)
	override val installedApps: Flow<List<AppEntry>> = flow
	suspend fun emit(apps: List<AppEntry>) = flow.emit(apps)
}

class FakeAppDetailsRepository : AppDetailsRepository {
	private val flow = MutableSharedFlow<AppDetails?>(replay = 1)
	var requestedPackage: String? = null
	override fun observeAppDetails(packageName: String): Flow<AppDetails?> {
		requestedPackage = packageName
		return flow
	}
	suspend fun emit(details: AppDetails?) = flow.emit(details)
}

class FakeSettingsRepository(initial: AppFilters = AppFilters()) : FilterSettingsRepository, ThemeSettingsRepository {
	private val _filters = MutableStateFlow(initial)
	override val filters: StateFlow<AppFilters> = _filters
	override fun updateFilters(transform: (AppFilters) -> AppFilters) = _filters.update(transform)

	private val _theme = MutableStateFlow(ThemeMode.SYSTEM)
	override val themeMode: StateFlow<ThemeMode> = _theme
	override fun setThemeMode(mode: ThemeMode) {
		_theme.value = mode
	}
}

class FakeApkFilesRepository(
	private val files: List<ApkFile> = emptyList(),
	private val archive: Result<File> = Result.success(File("archive.zip")),
) : ApkFilesRepository {
	override suspend fun getApkFiles(packageName: String) = files
	override suspend fun createZipArchive(packageName: String): File = archive.getOrThrow()
}

class FakeCrashReporter : CrashReporter {
	val exceptions = mutableListOf<Throwable>()
	override fun setUser(id: String) = Unit
	override fun log(message: String) = Unit
	override fun logException(throwable: Throwable) {
		exceptions += throwable
	}
}

fun appEntry(
	packageName: String,
	name: String = packageName,
	type: AppType = AppType.USER,
	lastUpdateTime: Long = 0,
) = AppEntry(packageName, name, lastUpdateTime, type, InstallerType.PLAY_STORE, 36)

fun appDetails(packageName: String = "com.example") = AppDetails(
	packageName = packageName,
	name = "Example",
	versionName = "1.2.3",
	versionCode = 123,
	minSdk = 24,
	targetSdk = 37,
	signature = "aa:bb",
	installerPackage = null,
	firstInstallTime = 1,
	lastUpdateTime = 2,
	isSystem = true,
	isDebuggable = false,
	isLargeHeap = false,
	isSupportsRtl = true,
	isHardwareAccelerated = true,
	hasLauncher = false,
	hasLeanbackLauncher = true,
)
