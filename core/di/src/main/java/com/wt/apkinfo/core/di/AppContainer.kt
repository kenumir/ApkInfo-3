package com.wt.apkinfo.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wt.apkinfo.core.data.BugsnagCrashReporter
import com.wt.apkinfo.core.data.FileApkFilesRepository
import com.wt.apkinfo.core.data.PackageChangesSource
import com.wt.apkinfo.core.data.PackageComponentsReader
import com.wt.apkinfo.core.data.PackageManagerAppDetailsRepository
import com.wt.apkinfo.core.data.PackageManagerInstalledAppsRepository
import com.wt.apkinfo.core.data.SharedPrefsSettingsRepository
import com.wt.apkinfo.core.data.SigningCertificateReader
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.policy.ContentPolicy
import com.wt.apkinfo.core.domain.policy.LocaleContentPolicy
import com.wt.apkinfo.core.domain.repository.ApkFilesRepository
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import com.wt.apkinfo.core.domain.repository.InstalledAppsRepository
import com.wt.apkinfo.core.ui.ViewModelFactories
import com.wt.apkinfo.core.ui.apk.ApkFilesViewModel
import com.wt.apkinfo.core.ui.details.AppDetailsViewModel
import com.wt.apkinfo.core.ui.icons.AppIconLoader
import com.wt.apkinfo.core.ui.list.AppListViewModel
import com.wt.apkinfo.core.ui.platform.PlatformActions
import com.wt.apkinfo.core.ui.settings.AppSettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn

/**
 * Composition root - the one place that knows the concrete implementations.
 * Everything is created lazily so the cold start builds only what the first screen needs.
 */
class AppContainer(context: Context, val config: AppConfig) : ViewModelFactories {

	private val appContext = context.applicationContext

	val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

	val crashReporter: CrashReporter by lazy { BugsnagCrashReporter(appContext, config) }

	val iconLoader: AppIconLoader by lazy { AppIconLoader(appContext) }

	private val settings by lazy { SharedPrefsSettingsRepository(appContext) }

	private val contentPolicy: ContentPolicy = LocaleContentPolicy()

	private val packageChanges by lazy {
		PackageChangesSource(appContext).changes.shareIn(appScope, SharingStarted.WhileSubscribed())
	}

	private val installedAppsRepository: InstalledAppsRepository by lazy {
		PackageManagerInstalledAppsRepository(appContext, packageChanges, appScope, crashReporter)
	}

	private val appDetailsRepository: AppDetailsRepository by lazy {
		PackageManagerAppDetailsRepository(
			context = appContext,
			packageChanges = packageChanges,
			componentsReader = PackageComponentsReader(appContext, crashReporter),
			certificateReader = SigningCertificateReader(appContext),
		)
	}

	private val apkFilesRepository: ApkFilesRepository by lazy {
		FileApkFilesRepository(appContext, appDetailsRepository)
	}

	/** Reads preferences once, off the main thread, before the first screen needs them. */
	fun warmUp() {
		settings
	}

	/** @param activityContext context able to start activities (an Activity). */
	fun platformActions(activityContext: Context): PlatformActions =
		PlatformActions.create(activityContext, config.market, crashReporter)

	override fun appList(): ViewModelProvider.Factory = viewModelFactory {
		initializer { AppListViewModel(installedAppsRepository, settings, contentPolicy) }
	}

	override fun appDetails(packageName: String): ViewModelProvider.Factory = viewModelFactory {
		initializer { AppDetailsViewModel(packageName, appDetailsRepository) }
	}

	override fun apkFiles(packageName: String): ViewModelProvider.Factory = viewModelFactory {
		initializer { ApkFilesViewModel(packageName, apkFilesRepository, crashReporter) }
	}

	override fun appSettings(): ViewModelProvider.Factory = viewModelFactory {
		initializer { AppSettingsViewModel(settings, config) }
	}
}
