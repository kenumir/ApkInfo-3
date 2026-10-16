package com.wt.apkinfo.core.data

import android.content.Context
import com.bugsnag.android.Bugsnag
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.platform.CrashReporter

/** Bugsnag reads its API key from the `com.bugsnag.android.API_KEY` manifest meta-data. */
class BugsnagCrashReporter(context: Context, config: AppConfig) : CrashReporter {

	init {
		Bugsnag.start(context)
		Bugsnag.addMetadata("app", "build_for_market", config.market.buildValue)
		Bugsnag.addMetadata("app", "tv", config.isTv)
	}

	override fun setUser(id: String) = Bugsnag.setUser(id, null, null)

	override fun log(message: String) = Bugsnag.leaveBreadcrumb(message)

	override fun logException(throwable: Throwable) = Bugsnag.notify(throwable)
}
