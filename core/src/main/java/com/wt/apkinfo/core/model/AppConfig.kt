package com.wt.apkinfo.core.model

/** Build-time configuration provided by the application module (mobile or TV). */
data class AppConfig(
	val versionName: String,
	val market: Market,
	val isDebug: Boolean,
	val isTv: Boolean,
	/** Sharing APK files / ZIP archives (only builds distributed outside Google Play). */
	val apkExportEnabled: Boolean,
)

enum class Market(val buildValue: String) {
	GOOGLE("google"),
	APK("apk");

	companion object {
		fun fromBuildValue(value: String): Market = entries.firstOrNull { it.buildValue == value } ?: GOOGLE
	}
}

/** Values persisted as ints in preferences (compatible with v2): 0 - system, 1 - light, 2 - dark. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }
