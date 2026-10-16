package com.wt.apkinfo.core.data

import android.content.Context
import android.content.pm.ComponentInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.wt.apkinfo.core.domain.model.ComponentEntry
import com.wt.apkinfo.core.domain.model.MetadataEntry
import com.wt.apkinfo.core.domain.model.PermissionEntry
import com.wt.apkinfo.core.domain.platform.CrashReporter

/**
 * Reads manifest entries of a package. Each kind is a separate PackageManager call - one combined
 * call can exceed the binder transaction limit for big apps (e.g. Google Play services).
 * A failing section is reported and returned empty instead of failing the whole details screen.
 */
class PackageComponentsReader(context: Context, private val crashReporter: CrashReporter) {

	private val pm: PackageManager = context.applicationContext.packageManager

	fun metadata(packageName: String): List<MetadataEntry> = read {
		val bundle = pm.packageInfoCompat(packageName, PackageManager.GET_META_DATA).applicationInfo?.metaData
		bundle?.keySet().orEmpty().map { key ->
			@Suppress("DEPRECATION")
			MetadataEntry(key = key, value = bundle?.get(key).toString())
		}
	}

	fun permissions(packageName: String): List<PermissionEntry> = read {
		val info = pm.packageInfoCompat(packageName, PackageManager.GET_PERMISSIONS)
		val declared = info.permissions.orEmpty().map {
			PermissionEntry(name = it.name, label = it.loadLabel(pm).toString().takeIf { label -> label != it.name })
		}
		val declaredNames = declared.map { it.name }.toSet()
		val requested = info.requestedPermissions.orEmpty()
			.filterNot { it in declaredNames }
			.map { PermissionEntry(it) }
		declared + requested
	}

	fun activities(packageName: String) = components(packageName, PackageManager.GET_ACTIVITIES) { it.activities }

	fun services(packageName: String) = components(packageName, PackageManager.GET_SERVICES) { it.services }

	fun receivers(packageName: String) = components(packageName, PackageManager.GET_RECEIVERS) { it.receivers }

	fun providers(packageName: String): List<ComponentEntry> = read {
		pm.packageInfoCompat(packageName, PackageManager.GET_PROVIDERS).providers.orEmpty().map {
			ComponentEntry(name = it.name, label = it.loadLabel(pm).toString(), authority = it.authority)
		}
	}

	private inline fun components(
		packageName: String,
		flag: Int,
		crossinline select: (PackageInfo) -> Array<out ComponentInfo>?,
	): List<ComponentEntry> = read {
		select(pm.packageInfoCompat(packageName, flag)).orEmpty().map {
			ComponentEntry(name = it.name, label = it.loadLabel(pm).toString())
		}
	}

	private inline fun <T> read(block: () -> List<T>): List<T> =
		runCatching(block).onFailure(crashReporter::logException).getOrDefault(emptyList())
}
