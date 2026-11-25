package com.wt.apkinfo.core.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.wt.apkinfo.core.domain.model.AppDetails
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart

/** Details of one package, refreshed whenever that package is updated or removed. */
@OptIn(ExperimentalCoroutinesApi::class)
class PackageManagerAppDetailsRepository(
	context: Context,
	private val packageChanges: Flow<String>,
	private val componentsReader: PackageComponentsReader,
	private val certificateReader: SigningCertificateReader,
	private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppDetailsRepository {

	private val pm: PackageManager = context.applicationContext.packageManager

	override fun observeAppDetails(packageName: String): Flow<AppDetails?> = packageChanges
		.filter { it == packageName }
		.onStart { emit(packageName) }
		.mapLatest { load(it) }
		.flowOn(ioDispatcher)

	private fun load(packageName: String): AppDetails? {
		val info = try {
			pm.packageInfoCompat(packageName)
		} catch (_: PackageManager.NameNotFoundException) {
			return null
		}
		val appInfo = info.applicationInfo ?: pm.applicationInfoCompat(packageName)
		// Some packages ship a launcher entry without a class name, which makes the platform throw an NPE.
		val launcherIntent = runCatching { pm.getLaunchIntentForPackage(packageName) }.getOrNull()
		val leanbackIntent = runCatching { pm.getLeanbackLaunchIntentForPackage(packageName) }.getOrNull()
		val name = (leanbackIntent ?: launcherIntent)
			?.let { pm.queryActivitiesCompat(it).firstOrNull()?.loadLabel(pm)?.cleanLabel() }
			?: appInfo.loadLabel(pm).cleanLabel()
			?: packageName

		return AppDetails(
			packageName = packageName,
			name = name,
			versionName = info.versionName,
			versionCode = info.versionCodeCompat,
			minSdk = appInfo.minSdkVersion,
			targetSdk = appInfo.targetSdkVersion,
			signature = certificateReader.sha1(packageName),
			installerPackage = pm.installerPackageCompat(packageName),
			firstInstallTime = info.firstInstallTime,
			lastUpdateTime = info.lastUpdateTime,
			isSystem = appInfo.hasFlag(ApplicationInfo.FLAG_SYSTEM),
			isDebuggable = appInfo.hasFlag(ApplicationInfo.FLAG_DEBUGGABLE),
			isLargeHeap = appInfo.hasFlag(ApplicationInfo.FLAG_LARGE_HEAP),
			isSupportsRtl = appInfo.hasFlag(ApplicationInfo.FLAG_SUPPORTS_RTL),
			isHardwareAccelerated = appInfo.hasFlag(ApplicationInfo.FLAG_HARDWARE_ACCELERATED),
			hasLauncher = launcherIntent != null,
			hasLeanbackLauncher = leanbackIntent != null,
			metadata = componentsReader.metadata(packageName),
			permissions = componentsReader.permissions(packageName),
			activities = componentsReader.activities(packageName),
			services = componentsReader.services(packageName),
			providers = componentsReader.providers(packageName),
			receivers = componentsReader.receivers(packageName),
		)
	}
}
