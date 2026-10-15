package com.wt.userinfo

import android.content.Context

/** Startup sequence of the statistics module, shared by the mobile and TV apps. */
object UserInfoStartup {

	/** Blocking IO - call from a background coroutine. */
	suspend fun run(context: Context, appVersionName: String, onUserId: (String) -> Unit) {
		val userInfo = UserInfo.setup(context, appVersionName)
		onUserId(userInfo.id)
		InstallReferrerFetcher.fetchIfNeeded(context, userInfo)
		userInfo.sync()
	}
}
