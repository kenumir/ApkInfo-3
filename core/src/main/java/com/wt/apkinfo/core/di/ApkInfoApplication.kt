package com.wt.apkinfo.core.di

import android.app.Application
import android.os.StrictMode
import com.wt.apkinfo.core.model.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Base Application shared by the mobile and TV apps. */
abstract class ApkInfoApplication : Application(), AppContainerOwner {

	final override lateinit var container: AppContainer
		private set

	protected abstract fun createConfig(): AppConfig

	override fun onCreate() {
		val config = createConfig()
		if (config.isDebug) {
			StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
		}
		super.onCreate()
		container = AppContainer(this, config)
		// Crash reporting must start right away; the rest is warmed up off the main thread.
		container.crashReporter
		container.appScope.launch(Dispatchers.IO) {
			container.settings
			onBackgroundInit(container)
		}
	}

	/** Called on a background thread right after start - for non-critical initialization. */
	protected open suspend fun onBackgroundInit(container: AppContainer) = Unit
}
