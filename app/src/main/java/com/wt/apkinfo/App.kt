package com.wt.apkinfo

import com.wt.apkinfo.core.di.ApkInfoApplication
import com.wt.apkinfo.core.di.AppContainer
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.model.Market
import com.wt.userinfo.UserInfoStartup

class App : ApkInfoApplication() {

	override fun createConfig() = AppConfig(
		versionName = BuildConfig.APP_VERSION_NAME,
		market = Market.fromBuildValue(BuildConfig.BUILD_FOR_MARKET),
		isDebug = BuildConfig.DEBUG,
		isTv = false,
	)

	override suspend fun onBackgroundInit(container: AppContainer) {
		UserInfoStartup.run(this, BuildConfig.APP_VERSION_NAME, container.crashReporter::setUser)
	}
}
