package com.wt.apkinfo.core.domain

import com.wt.apkinfo.core.model.ApkFile
import com.wt.apkinfo.core.model.AppDetails
import com.wt.apkinfo.core.model.AppEntry
import com.wt.apkinfo.core.model.AppFilters
import com.wt.apkinfo.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

interface AppsRepository {
	/** All installed packages; re-emitted whenever a package is installed, updated or removed. */
	val installedApps: Flow<List<AppEntry>>

	/** Emits the package name of every installed, updated or removed package. */
	val packageChanges: Flow<String>

	/** @return details or `null` when the package is not installed. */
	suspend fun getAppDetails(packageName: String): AppDetails?
}

interface ApkFilesRepository {
	suspend fun getApkFiles(packageName: String): List<ApkFile>

	/** Packs all APK files of the package together with an `info.txt` into a ZIP in the cache directory. */
	suspend fun createZipArchive(packageName: String): File
}

interface SettingsRepository {
	val filters: StateFlow<AppFilters>
	val themeMode: StateFlow<ThemeMode>

	fun updateFilters(transform: (AppFilters) -> AppFilters)
	fun setThemeMode(mode: ThemeMode)
}
