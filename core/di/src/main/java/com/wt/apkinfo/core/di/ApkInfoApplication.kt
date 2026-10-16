package com.wt.apkinfo.core.di

import android.app.Application
import android.content.Context
import android.os.StrictMode
import com.wt.apkinfo.core.domain.model.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Base Application shared by the mobile and TV apps; owns the [AppContainer]. */
abstract class ApkInfoApplication : Application() {

	lateinit var container: AppContainer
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
			container.warmUp()
			onBackgroundInit(container)
		}
	}

	/** Called on a background thread right after start - for non-critical initialization. */
	protected open suspend fun onBackgroundInit(container: AppContainer) = Unit
}

val Context.appContainer: AppContainer
	get() = (applicationContext as ApkInfoApplication).container
