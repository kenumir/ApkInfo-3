package com.wt.apkinfo.core.di

import android.app.Application
import android.os.StrictMode
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.repository.ThemeSettingsRepository
import dagger.Lazy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Base Application shared by the mobile and TV apps. Subclasses are annotated with
 * `@HiltAndroidApp`, so the fields below are injected right before [onCreate] runs.
 */
abstract class ApkInfoApplication : Application() {

	@Inject lateinit var config: AppConfig

	/** Crash reporting must start right away, so it is injected eagerly. */
	@Inject lateinit var crashReporter: CrashReporter

	@Inject @ApplicationScope lateinit var appScope: CoroutineScope

	@Inject lateinit var themeSettings: Lazy<ThemeSettingsRepository>

	override fun onCreate() {
		if (config.isDebug) {
			StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
		}
		super.onCreate()
		appScope.launch(Dispatchers.IO) {
			// Reads preferences once, off the main thread, before the first screen needs them.
			themeSettings.get()
			onBackgroundInit()
		}
	}

	/** Called on a background thread right after start - for non-critical initialization. */
	protected open suspend fun onBackgroundInit() = Unit
}
