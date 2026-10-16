package com.wt.apkinfo.core.data

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build

internal fun PackageManager.installedPackagesCompat(flags: Int = 0): List<PackageInfo> =
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
	} else {
		@Suppress("DEPRECATION")
		getInstalledPackages(flags)
	}

internal fun PackageManager.packageInfoCompat(packageName: String, flags: Int = 0): PackageInfo =
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
	} else {
		@Suppress("DEPRECATION")
		getPackageInfo(packageName, flags)
	}

internal fun PackageManager.applicationInfoCompat(packageName: String, flags: Int = 0): ApplicationInfo =
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(flags.toLong()))
	} else {
		@Suppress("DEPRECATION")
		getApplicationInfo(packageName, flags)
	}

internal fun PackageManager.queryActivitiesCompat(intent: Intent): List<ResolveInfo> =
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
	} else {
		@Suppress("DEPRECATION")
		queryIntentActivities(intent, 0)
	}

internal fun PackageManager.installerPackageCompat(packageName: String): String? = try {
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
		getInstallSourceInfo(packageName).installingPackageName
	} else {
		@Suppress("DEPRECATION")
		getInstallerPackageName(packageName)
	}
} catch (_: Exception) {
	null
}?.takeIf { it.isNotEmpty() }

internal val PackageInfo.versionCodeCompat: Long
	get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
		longVersionCode
	} else {
		@Suppress("DEPRECATION")
		versionCode.toLong()
	}

internal fun ApplicationInfo.hasFlag(flag: Int): Boolean = flags and flag != 0

/** Label without surrounding whitespace and invisible format characters; `null` when nothing is left. */
internal fun CharSequence.cleanLabel(): String? =
	toString()
		.trim { it.isWhitespace() || Character.getType(it) == Character.FORMAT.toInt() }
		.takeIf { it.isNotEmpty() }
