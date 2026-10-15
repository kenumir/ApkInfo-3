package com.wt.userinfo

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.edit
import java.util.UUID

/**
 * Anonymous installation statistics (same server API and same preferences as v2).
 *
 * v2 used WorkManager + OkHttp + Gson. v3 keeps pending reports as flags in preferences and sends
 * them with a plain HttpURLConnection when the app starts - much smaller and no extra startup cost.
 * Call [sync] from a background thread.
 */
class UserInfo private constructor(
	context: Context,
	private val appVersionName: String,
	private val api: UserInfoApi,
) {
	private val appContext = context.applicationContext
	private val prefs: SharedPreferences =
		appContext.getSharedPreferences("${appContext.packageName}.userinfo", Context.MODE_PRIVATE)

	val id: String by lazy {
		prefs.getString(KEY_UUID, null)
			?: UUID.randomUUID().toString().also { prefs.edit { putString(KEY_UUID, it) } }
	}

	val installReferrer: String?
		get() = prefs.getString(KEY_INSTALL_REFERRER, null)

	init {
		prefs.edit {
			// v2 flag: when set, the first report was already queued (WorkManager in v2).
			if (!prefs.getBoolean(KEY_USER_INFO_ENQUEUED, false)) {
				putBoolean(KEY_USER_INFO_ENQUEUED, true)
				putBoolean(KEY_PENDING_USER_INFO, true)
			}
			if (prefs.getString(KEY_LAST_VERSION, null) != appVersionName) {
				putString(KEY_LAST_VERSION, appVersionName)
				putBoolean(KEY_PENDING_VERSION, true)
			}
		}
	}

	fun saveInstallReferrer(value: String?) {
		prefs.edit {
			putString(KEY_INSTALL_REFERRER, value)
			if (!value.isNullOrEmpty()) putBoolean(KEY_PENDING_REFERRER, true)
		}
	}

	/** Sends pending reports. Blocking - call off the main thread. */
	fun sync() {
		if (!isOnline()) return
		send(KEY_PENDING_USER_INFO) { api.sendUserInfo(id, appVersionName) }
		send(KEY_PENDING_VERSION) { api.sendVersionUpdate(id, appVersionName) }
		send(KEY_PENDING_REFERRER) { api.sendInstallReferrer(id, appVersionName, installReferrer) }
	}

	private inline fun send(pendingKey: String, request: () -> Boolean) {
		if (!prefs.getBoolean(pendingKey, false)) return
		val attemptsKey = pendingKey + ATTEMPTS_SUFFIX
		val attempts = prefs.getInt(attemptsKey, 0)
		val done = attempts >= MAX_ATTEMPTS || request()
		prefs.edit {
			if (done) {
				remove(pendingKey)
				remove(attemptsKey)
			} else {
				putInt(attemptsKey, attempts + 1)
			}
		}
	}

	private fun isOnline(): Boolean = runCatching {
		val cm = appContext.getSystemService(ConnectivityManager::class.java)
		cm.getNetworkCapabilities(cm.activeNetwork)
			?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
	}.getOrDefault(false)

	companion object {
		private const val KEY_UUID = "uuid"
		private const val KEY_INSTALL_REFERRER = "install_referrer"
		private const val KEY_USER_INFO_ENQUEUED = "user_info_work_enqueued"
		private const val KEY_LAST_VERSION = "app_last_version_name"
		private const val KEY_PENDING_USER_INFO = "pending_user_info"
		private const val KEY_PENDING_VERSION = "pending_version"
		private const val KEY_PENDING_REFERRER = "pending_install_referrer"
		private const val ATTEMPTS_SUFFIX = "_attempts"
		private const val MAX_ATTEMPTS = 15

		@Volatile
		private var instance: UserInfo? = null

		/** Reads preferences - call off the main thread. */
		fun setup(context: Context, appVersionName: String): UserInfo =
			instance ?: synchronized(this) {
				instance ?: UserInfo(context, appVersionName, UserInfoApi(context)).also { instance = it }
			}
	}
}
