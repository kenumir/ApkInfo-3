package com.wt.apkinfo.core.domain

import java.io.File

/** Platform actions triggered from the UI (implemented on top of Android intents). */
interface AppActions {
	/** @param preferLeanback `true` on TV - prefer the leanback launcher activity. */
	fun launch(packageName: String, preferLeanback: Boolean)
	fun uninstall(packageName: String)
	fun openSystemDetails(packageName: String)
	fun openInStore(packageName: String)
	fun openUrl(url: String)
	fun copyToClipboard(text: String)
	fun shareFile(file: File, mimeType: String)
}
