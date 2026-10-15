package com.wt.apkinfo.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.domain.AppsRepository
import com.wt.apkinfo.core.domain.CrashReporter
import com.wt.apkinfo.core.model.AppDetails
import com.wt.apkinfo.core.model.AppEntry
import com.wt.apkinfo.core.model.AppType
import com.wt.apkinfo.core.model.DetailItem
import com.wt.apkinfo.core.model.DetailSection
import com.wt.apkinfo.core.model.InstallerType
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
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * [AppsRepository] backed by [PackageManager].
 *
 * The full list is loaded once (in parallel chunks) and cached as a shared flow;
 * filtering and sorting happen in memory, so changing filters never touches the PackageManager.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class PackageManagerAppsRepository(
	context: Context,
	override val packageChanges: Flow<String>,
	scope: CoroutineScope,
	private val crashReporter: CrashReporter,
	private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppsRepository {

	private val appContext = context.applicationContext
	private val pm: PackageManager = appContext.packageManager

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
		val isSystem = appInfo?.hasFlag(ApplicationInfo.FLAG_SYSTEM) == true
		val isDebuggable = appInfo?.hasFlag(ApplicationInfo.FLAG_DEBUGGABLE) == true
		val type = when {
			isSystem -> AppType.SYSTEM
			isDebuggable -> AppType.DEBUG
			launcher != null -> AppType.USER
			else -> AppType.OTHER
		}
		val label = (launcher?.loadLabel(pm) ?: appInfo?.loadLabel(pm))?.cleanLabel() ?: packageName
		return AppEntry(
			packageName = packageName,
			name = label,
			lastUpdateTime = info.lastUpdateTime,
			type = type,
			installer = InstallerType.fromInstallerPackage(pm.installerPackageCompat(packageName)),
			targetSdk = appInfo?.targetSdkVersion ?: 0,
		)
	}

	override suspend fun getAppDetails(packageName: String): AppDetails? = withContext(ioDispatcher) {
		val info = try {
			pm.packageInfoCompat(packageName)
		} catch (_: PackageManager.NameNotFoundException) {
			return@withContext null
		}
		val appInfo = info.applicationInfo ?: pm.applicationInfoCompat(packageName)

		val launcherIntent = pm.getLaunchIntentForPackage(packageName)
		val leanbackIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
		val name = (leanbackIntent ?: launcherIntent)
			?.let { pm.queryActivitiesCompat(it).firstOrNull()?.loadLabel(pm)?.cleanLabel() }
			?: appInfo.loadLabel(pm).cleanLabel()
			?: packageName

		val isLargeHeap = appInfo.hasFlag(ApplicationInfo.FLAG_LARGE_HEAP)
		val isSupportsRtl = appInfo.hasFlag(ApplicationInfo.FLAG_SUPPORTS_RTL)
		val isHwAccelerated = appInfo.hasFlag(ApplicationInfo.FLAG_HARDWARE_ACCELERATED)

		AppDetails(
			packageName = packageName,
			name = name,
			versionName = info.versionName,
			versionCode = info.versionCodeCompat,
			minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) appInfo.minSdkVersion else 0,
			targetSdk = appInfo.targetSdkVersion,
			signature = signatureSha1(packageName),
			installerPackage = pm.installerPackageCompat(packageName),
			firstInstallTime = info.firstInstallTime,
			lastUpdateTime = info.lastUpdateTime,
			isSystem = appInfo.hasFlag(ApplicationInfo.FLAG_SYSTEM),
			isDebuggable = appInfo.hasFlag(ApplicationInfo.FLAG_DEBUGGABLE),
			isLargeHeap = isLargeHeap,
			isSupportsRtl = isSupportsRtl,
			isHardwareAccelerated = isHwAccelerated,
			hasLauncher = launcherIntent != null,
			hasLeanbackLauncher = leanbackIntent != null,
			sections = mapOf(
				DetailSection.METADATA to metadata(packageName),
				DetailSection.PERMISSIONS to permissions(packageName),
				DetailSection.ACTIVITIES to components(packageName, PackageManager.GET_ACTIVITIES) { it.activities },
				DetailSection.SERVICES to components(packageName, PackageManager.GET_SERVICES) { it.services },
				DetailSection.PROVIDERS to providers(packageName),
				DetailSection.RECEIVERS to components(packageName, PackageManager.GET_RECEIVERS) { it.receivers },
				DetailSection.OTHER_PROPERTIES to listOf(
					DetailItem(isLargeHeap.toString(), appContext.getString(R.string.details_property_large_heap)),
					DetailItem(isHwAccelerated.toString(), appContext.getString(R.string.details_property_hw_accelerated)),
					DetailItem(isSupportsRtl.toString(), appContext.getString(R.string.details_property_rtl_supported)),
				),
			),
		)
	}

	// Each section is a separate PackageManager call - one combined call can exceed
	// the binder transaction limit for big apps (e.g. Google Play services).
	private inline fun section(block: () -> List<DetailItem>): List<DetailItem> =
		runCatching(block).onFailure(crashReporter::logException).getOrDefault(emptyList())

	private fun metadata(packageName: String) = section {
		val bundle = pm.packageInfoCompat(packageName, PackageManager.GET_META_DATA).applicationInfo?.metaData
		bundle?.keySet().orEmpty().map { key ->
			@Suppress("DEPRECATION")
			DetailItem(value = bundle?.get(key).toString(), caption = key)
		}
	}

	private inline fun components(
		packageName: String,
		flag: Int,
		crossinline select: (PackageInfo) -> Array<out android.content.pm.ComponentInfo>?,
	) = section {
		select(pm.packageInfoCompat(packageName, flag)).orEmpty().map {
			DetailItem(value = it.loadLabel(pm).toString(), caption = it.name)
		}
	}

	private fun providers(packageName: String) = section {
		pm.packageInfoCompat(packageName, PackageManager.GET_PROVIDERS).providers.orEmpty().map {
			DetailItem(value = it.loadLabel(pm).toString(), caption = it.name, extra = it.authority)
		}
	}

	private fun permissions(packageName: String) = section {
		val info = pm.packageInfoCompat(packageName, PackageManager.GET_PERMISSIONS)
		val declared = info.permissions.orEmpty().map {
			val label = it.loadLabel(pm).toString()
			if (label == it.name) DetailItem(it.name) else DetailItem(value = it.name, caption = label)
		}
		val declaredNames = declared.map { it.value }.toSet()
		val requested = info.requestedPermissions.orEmpty()
			.filterNot { it in declaredNames }
			.map { DetailItem(it) }
		declared + requested
	}

	private fun signatureSha1(packageName: String): String? = runCatching {
		val certificate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			val signingInfo = pm.packageInfoCompat(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
			if (signingInfo?.hasMultipleSigners() == true) {
				signingInfo.apkContentsSigners?.firstOrNull()
			} else {
				signingInfo?.signingCertificateHistory?.firstOrNull()
			}
		} else {
			@Suppress("DEPRECATION")
			pm.packageInfoCompat(packageName, PackageManager.GET_SIGNATURES).signatures?.firstOrNull()
		}
		certificate?.toByteArray()?.let { bytes ->
			MessageDigest.getInstance("SHA-1").digest(bytes).joinToString(":") { "%02x".format(it) }
		}
	}.getOrNull()

	private companion object {
		const val LOAD_CHUNK_SIZE = 48
		const val PACKAGE_CHANGES_DEBOUNCE_MS = 500L
		const val KEEP_CACHE_MS = 60_000L
	}
}
