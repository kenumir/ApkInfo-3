package com.wt.apkinfo.core.domain.repository

import com.wt.apkinfo.core.domain.model.ApkFile
import com.wt.apkinfo.core.domain.model.AppDetails
import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

interface InstalledAppsRepository {
	/** All installed packages; re-emitted whenever a package is installed, updated or removed. */
	val installedApps: Flow<List<AppEntry>>
}

interface AppDetailsRepository {
	/** Details of the package, refreshed when it changes; `null` when it is not installed. */
	fun observeAppDetails(packageName: String): Flow<AppDetails?>
}

interface ApkFilesRepository {
	suspend fun getApkFiles(packageName: String): List<ApkFile>

	/** Packs all APK files of the package together with an `info.txt` into a ZIP file. */
	suspend fun createZipArchive(packageName: String): File
}

interface FilterSettingsRepository {
	val filters: StateFlow<AppFilters>
	fun updateFilters(transform: (AppFilters) -> AppFilters)
}

interface ThemeSettingsRepository {
	val themeMode: StateFlow<ThemeMode>
	fun setThemeMode(mode: ThemeMode)
}
