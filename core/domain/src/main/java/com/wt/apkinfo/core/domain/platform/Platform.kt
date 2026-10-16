package com.wt.apkinfo.core.domain.platform

import java.io.File

/** Actions on another installed application. */
interface AppLauncher {
	/** @param preferLeanback `true` on TV - prefer the leanback launcher activity. */
	fun launch(packageName: String, preferLeanback: Boolean)
	fun uninstall(packageName: String)
	fun openSystemDetails(packageName: String)
	fun openInStore(packageName: String)
}

fun interface UrlOpener {
	fun openUrl(url: String)
}

fun interface Clipboard {
	fun copy(text: String)
}

fun interface FileSharer {
	fun share(file: File, mimeType: String)
}

interface CrashReporter {
	fun setUser(id: String)
	fun log(message: String)
	fun logException(throwable: Throwable)
}
