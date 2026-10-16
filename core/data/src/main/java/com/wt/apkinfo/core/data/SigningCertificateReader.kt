package com.wt.apkinfo.core.data

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import java.security.MessageDigest

/** SHA-1 fingerprint of the signing certificate (same algorithm and format as v2). */
class SigningCertificateReader(context: Context) {

	private val pm: PackageManager = context.applicationContext.packageManager

	fun sha1(packageName: String): String? = runCatching {
		certificate(packageName)?.toByteArray()?.let { bytes ->
			MessageDigest.getInstance("SHA-1").digest(bytes).joinToString(":") { "%02x".format(it) }
		}
	}.getOrNull()

	private fun certificate(packageName: String): Signature? =
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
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
}
