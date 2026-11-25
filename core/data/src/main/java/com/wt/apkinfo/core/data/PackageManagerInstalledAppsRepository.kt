package com.wt.apkinfo.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import com.wt.apkinfo.core.domain.model.AppEntry
import com.wt.apkinfo.core.domain.model.AppType
import com.wt.apkinfo.core.domain.model.InstallerType
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.repository.InstalledAppsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn

/**
 * Installed applications from the [PackageManager].
 *
 * The full list is loaded once (in parallel chunks) and cached as a shared flow; filtering and
 * sorting happen in memory, so changing filters never touches the PackageManager.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class PackageManagerInstalledAppsRepository(
	context: Context,
	packageChanges: Flow<String>,
	scope: CoroutineScope,
	private val crashReporter: CrashReporter,
	private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : InstalledAppsRepository {

	private val pm: PackageManager = context.applicationContext.packageManager

	override val installedApps: Flow<List<AppEntry>> = packageChanges
		.debounce(PACKAGE_CHANGES_DEBOUNCE_MS)
		.map { }
		.onStart { emit(Unit) }
		.mapLatest { loadInstalledApps() }
		.flowOn(ioDispatcher)
		.shareIn(scope, SharingStarted.WhileSubscribed(KEEP_CACHE_MS), replay = 1)

	private suspend fun loadInstalledApps(): List<AppEntry> = coroutineScope {
		// Two queries for all launcher entries instead of one query per package (v2).
		val launchers = launcherActivities(Intent.CATEGORY_LAUNCHER)
		val leanbackLaunchers = launcherActivities(Intent.CATEGORY_LEANBACK_LAUNCHER)
		val packages = runCatching { pm.installedPackagesCompat() }
			.onFailure(crashReporter::logException)
			.getOrDefault(emptyList())

		packages
			.chunked(LOAD_CHUNK_SIZE)
			.map { chunk ->
				async {
					chunk.mapNotNull { info ->
						runCatching { toEntry(info, launchers, leanbackLaunchers) }.getOrNull()
					}
				}
			}
			.awaitAll()
			.flatten()
	}

	private fun launcherActivities(category: String): Map<String, ResolveInfo> = runCatching {
		pm.queryActivitiesCompat(Intent(Intent.ACTION_MAIN).addCategory(category))
			.filter { it.activityInfo != null }
			.distinctBy { it.activityInfo.packageName }
			.associateBy { it.activityInfo.packageName }
	}.getOrDefault(emptyMap())

	private fun toEntry(
		info: PackageInfo,
		launchers: Map<String, ResolveInfo>,
		leanbackLaunchers: Map<String, ResolveInfo>,
	): AppEntry {
		val packageName = info.packageName
		val appInfo = info.applicationInfo
		val launcher = launchers[packageName] ?: leanbackLaunchers[packageName]
		val type = when {
			appInfo?.hasFlag(ApplicationInfo.FLAG_SYSTEM) == true -> AppType.SYSTEM
			appInfo?.hasFlag(ApplicationInfo.FLAG_DEBUGGABLE) == true -> AppType.DEBUG
			launcher != null -> AppType.USER
			else -> AppType.OTHER
		}
		return AppEntry(
			packageName = packageName,
			// loadLabel can throw for broken resources; keep the app listed under its package name.
			name = runCatching { (launcher?.loadLabel(pm) ?: appInfo?.loadLabel(pm))?.cleanLabel() }.getOrNull()
				?: packageName,
			lastUpdateTime = info.lastUpdateTime,
			type = type,
			installer = InstallerType.fromInstallerPackage(pm.installerPackageCompat(packageName)),
			targetSdk = appInfo?.targetSdkVersion ?: 0,
		)
	}

	private companion object {
		const val LOAD_CHUNK_SIZE = 48
		const val PACKAGE_CHANGES_DEBOUNCE_MS = 500L
		const val KEEP_CACHE_MS = 60_000L
	}
}
