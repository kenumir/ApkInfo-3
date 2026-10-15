package com.wt.userinfo

import android.content.Context
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** Reads the Google Play install referrer once (only while it was not stored yet). */
object InstallReferrerFetcher {

	private const val TIMEOUT_MS = 10_000L

	suspend fun fetchIfNeeded(context: Context, userInfo: UserInfo) {
		if (!userInfo.installReferrer.isNullOrEmpty()) return
		val referrer = withTimeoutOrNull(TIMEOUT_MS) { fetch(context) } ?: return
		userInfo.saveInstallReferrer(referrer)
	}

	private suspend fun fetch(context: Context): String? = suspendCancellableCoroutine { cont ->
		val client = InstallReferrerClient.newBuilder(context.applicationContext).build()
		cont.invokeOnCancellation { runCatching { client.endConnection() } }
		try {
			client.startConnection(object : InstallReferrerStateListener {
				override fun onInstallReferrerSetupFinished(responseCode: Int) {
					val result = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
						runCatching { client.installReferrer.installReferrer }.getOrNull()
					} else {
						null
					}
					runCatching { client.endConnection() }
					if (cont.isActive) cont.resume(result)
				}

				override fun onInstallReferrerServiceDisconnected() {
					if (cont.isActive) cont.resume(null)
				}
			})
		} catch (_: Exception) {
			if (cont.isActive) cont.resume(null)
		}
	}
}
