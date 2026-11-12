package com.wt.userinfo

import android.content.Context

/** Startup sequence of the statistics module, shared by the mobile and TV apps. */
object UserInfoStartup {

	/**
	 * Blocking IO - call from a background coroutine.
	 * @param fromPlayStore `false` for builds distributed outside Google Play - there is no install
	 * referrer to fetch, and without the Play Store the fetch would be retried on every start.
	 */
	suspend fun run(context: Context, appVersionName: String, fromPlayStore: Boolean, onUserId: (String) -> Unit) {
		val userInfo = UserInfo.setup(context, appVersionName)
		onUserId(userInfo.id)
		if (fromPlayStore) InstallReferrerFetcher.fetchIfNeeded(context, userInfo)
		userInfo.sync()
	}
}
