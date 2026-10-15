package com.wt.userinfo

import android.content.Context
import android.os.Build
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Minimal HTTP client for the statistics server - no external networking libraries. */
internal class UserInfoApi(context: Context) {

	private val appContext = context.applicationContext

	fun sendUserInfo(uuid: String, versionName: String): Boolean =
		post(URL_USER_INFO, versionName, baseJson(uuid).put("app_version_name", versionName))

	fun sendVersionUpdate(uuid: String, versionName: String): Boolean =
		post(URL_UPDATE, versionName, baseJson(uuid).put("app_version_name_update", versionName))

	fun sendInstallReferrer(uuid: String, versionName: String, referrer: String?): Boolean =
		post(
			URL_UPDATE,
			versionName,
			baseJson(uuid)
				.put("app_version_name", versionName)
				.put("install_referrer", referrer ?: JSONObject.NULL),
		)

	private fun baseJson(uuid: String) = JSONObject()
		.put("uuid", uuid)
		.put("installer_package", installerPackage() ?: JSONObject.NULL)
		.put("build_board", Build.BOARD)
		.put("build_brand", Build.BRAND)
		.put("build_manufacturer", Build.MANUFACTURER)
		.put("build_display", Build.DISPLAY)
		.put("build_model", Build.MODEL)
		.put("build_product", Build.PRODUCT)
		.put("build_version_sdk_int", Build.VERSION.SDK_INT.toString())
		.put("build_version_codename", Build.VERSION.CODENAME)
		.put("build_version_release", Build.VERSION.RELEASE)
		.put("build_version_security_patch", Build.VERSION.SECURITY_PATCH)

	private fun installerPackage(): String? = runCatching {
		val pm = appContext.packageManager
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			pm.getInstallSourceInfo(appContext.packageName).installingPackageName
		} else {
			@Suppress("DEPRECATION")
			pm.getInstallerPackageName(appContext.packageName)
		}
	}.getOrNull()

	private fun post(url: String, versionName: String, body: JSONObject): Boolean {
		var connection: HttpURLConnection? = null
		return try {
			connection = (URL(url).openConnection() as HttpURLConnection).apply {
				requestMethod = "POST"
				connectTimeout = TIMEOUT_MS
				readTimeout = TIMEOUT_MS
				doOutput = true
				setRequestProperty("Content-Type", "application/json; charset=utf-8")
				setRequestProperty("User-Agent", "Apk Info v$versionName")
				setRequestProperty("X-Api-Secret", BuildConfig.API_SECRET)
			}
			connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
			val code = connection.responseCode
			if (BuildConfig.DEBUG) Log.i(TAG, "POST $url -> $code")
			code in 200..299
		} catch (e: Exception) {
			if (BuildConfig.DEBUG) Log.e(TAG, "POST $url failed", e)
			false
		} finally {
			connection?.disconnect()
		}
	}

	private companion object {
		const val TAG = "apkinfo"
		const val TIMEOUT_MS = 15_000
		const val URL_USER_INFO = "https://fpstest.kenumir.pl/api/v2/apkinfo"
		const val URL_UPDATE = "https://fpstest.kenumir.pl/api/v2/apkinfo_update"
	}
}
