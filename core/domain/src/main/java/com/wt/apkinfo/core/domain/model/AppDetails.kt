package com.wt.apkinfo.core.domain.model

data class AppDetails(
	val packageName: String,
	val name: String,
	val versionName: String?,
	val versionCode: Long,
	val minSdk: Int,
	val targetSdk: Int,
	val signature: String?,
	val installerPackage: String?,
	val firstInstallTime: Long,
	val lastUpdateTime: Long,
	val isSystem: Boolean,
	val isDebuggable: Boolean,
	val isLargeHeap: Boolean,
	val isSupportsRtl: Boolean,
	val isHardwareAccelerated: Boolean,
	val hasLauncher: Boolean,
	val hasLeanbackLauncher: Boolean,
	val metadata: List<MetadataEntry> = emptyList(),
	val permissions: List<PermissionEntry> = emptyList(),
	val activities: List<ComponentEntry> = emptyList(),
	val services: List<ComponentEntry> = emptyList(),
	val providers: List<ComponentEntry> = emptyList(),
	val receivers: List<ComponentEntry> = emptyList(),
) {
	val canLaunch: Boolean get() = hasLauncher || hasLeanbackLauncher
}

data class MetadataEntry(val key: String, val value: String)

/** @param label human readable label, `null` when the system has none (or it equals the name). */
data class PermissionEntry(val name: String, val label: String? = null)

/** Activity, service, receiver or content provider ([authority] only for providers). */
data class ComponentEntry(val name: String, val label: String, val authority: String? = null)
