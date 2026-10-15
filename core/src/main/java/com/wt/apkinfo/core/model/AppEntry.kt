package com.wt.apkinfo.core.model

import androidx.compose.runtime.Immutable

/** Single row of the installed applications list. */
@Immutable
data class AppEntry(
	val packageName: String,
	val name: String,
	val lastUpdateTime: Long,
	val type: AppType,
	val installer: InstallerType,
	val targetSdk: Int,
)

enum class AppType {
	/** Has a launcher (phone or TV) entry and is neither system nor debuggable. */
	USER,
	SYSTEM,
	DEBUG,
	/** No launcher entry, not system, not debuggable. */
	OTHER,
}

enum class InstallerType {
	PLAY_STORE,
	APP_GALLERY,
	NONE,
	OTHER;

	companion object {
		fun fromInstallerPackage(installer: String?): InstallerType = when (installer) {
			"com.android.vending" -> PLAY_STORE
			"com.huawei.appmarket" -> APP_GALLERY
			null, "" -> NONE
			else -> OTHER
		}
	}
}
