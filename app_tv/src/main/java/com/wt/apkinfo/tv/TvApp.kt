package com.wt.apkinfo.tv

import com.wt.apkinfo.core.di.ApkInfoApplication
import com.wt.apkinfo.core.di.AppContainer
import com.wt.apkinfo.core.model.AppConfig
import com.wt.apkinfo.core.model.Market
import com.wt.userinfo.UserInfoStartup

class TvApp : ApkInfoApplication() {

	override fun createConfig() = AppConfig(
		versionName = BuildConfig.APP_VERSION_NAME,
		market = Market.fromBuildValue(BuildConfig.BUILD_FOR_MARKET),
		isDebug = BuildConfig.DEBUG,
		isTv = true,
		apkExportEnabled = false,
	)

	override suspend fun onBackgroundInit(container: AppContainer) {
		UserInfoStartup.run(this, BuildConfig.APP_VERSION_NAME, container.crashReporter::setUser)
	}
}
