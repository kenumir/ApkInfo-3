package com.wt.apkinfo.tv

import com.wt.apkinfo.core.di.ApkInfoApplication
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.model.Market
import com.wt.userinfo.UserInfoStartup
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@HiltAndroidApp
class TvApp : ApkInfoApplication() {

	override suspend fun onBackgroundInit() {
		UserInfoStartup.run(this, BuildConfig.APP_VERSION_NAME, config.market == Market.GOOGLE, crashReporter::setUser)
	}
}

/** Build-specific configuration consumed by the shared modules. */
@Module
@InstallIn(SingletonComponent::class)
internal object AppConfigModule {

	@Provides
	@Singleton
	fun appConfig() = AppConfig(
		versionName = BuildConfig.APP_VERSION_NAME,
		market = Market.fromBuildValue(BuildConfig.BUILD_FOR_MARKET),
		isDebug = BuildConfig.DEBUG,
		isTv = true,
	)
}
