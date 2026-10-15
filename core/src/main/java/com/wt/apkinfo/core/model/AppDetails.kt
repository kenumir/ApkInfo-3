package com.wt.apkinfo.core.model

import androidx.compose.runtime.Immutable

@Immutable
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
	val sections: Map<DetailSection, List<DetailItem>>,
) {
	fun items(section: DetailSection): List<DetailItem> = sections[section].orEmpty()

	/** Text copied to clipboard from the details screen (same format as v2). */
	fun toClipboardText(): String =
		"Name: $name\nPackage: $packageName\nSignature: $signature\n" +
			"Version name: $versionName\nVersion Code: $versionCode"
}

/** Expandable "More info" sections of the details screen. */
enum class DetailSection {
	METADATA,
	PERMISSIONS,
	ACTIVITIES,
	SERVICES,
	PROVIDERS,
	RECEIVERS,
	OTHER_PROPERTIES,
}

/**
 * One row in a details section: optional small [caption] above the main [value]
 * and an optional [extra] line below it.
 */
@Immutable
data class DetailItem(
	val value: String,
	val caption: String? = null,
	val extra: String? = null,
) {
	fun toClipboardText(): String = listOfNotNull(caption, value, extra).joinToString(" - ")
}
