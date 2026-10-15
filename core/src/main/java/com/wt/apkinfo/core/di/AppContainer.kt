package com.wt.apkinfo.core.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wt.apkinfo.core.crash.BugsnagCrashReporter
import com.wt.apkinfo.core.data.FileApkFilesRepository
import com.wt.apkinfo.core.data.PackageChangesSource
import com.wt.apkinfo.core.data.PackageManagerAppsRepository
import com.wt.apkinfo.core.data.SharedPrefsSettingsRepository
import com.wt.apkinfo.core.domain.ApkFilesRepository
import com.wt.apkinfo.core.domain.AppActions
import com.wt.apkinfo.core.domain.AppsRepository
import com.wt.apkinfo.core.domain.ContentPolicy
import com.wt.apkinfo.core.domain.CrashReporter
import com.wt.apkinfo.core.domain.LocaleContentPolicy
import com.wt.apkinfo.core.domain.SettingsRepository
import com.wt.apkinfo.core.icons.AppIconLoader
import com.wt.apkinfo.core.model.AppConfig
import com.wt.apkinfo.core.platform.AndroidAppActions
import com.wt.apkinfo.core.ui.ApkFilesViewModel
import com.wt.apkinfo.core.ui.AppDetailsViewModel
import com.wt.apkinfo.core.ui.AppListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn

/**
 * Manual dependency injection - a single object graph per process.
 * Everything is created lazily so the cold start does only what the first screen needs.
 */
class AppContainer(context: Context, val config: AppConfig) {

	private val appContext = context.applicationContext

	val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

	val crashReporter: CrashReporter by lazy { BugsnagCrashReporter(appContext, config) }

	val settings: SettingsRepository by lazy { SharedPrefsSettingsRepository(appContext) }

	val contentPolicy: ContentPolicy = LocaleContentPolicy()

	val iconLoader: AppIconLoader by lazy { AppIconLoader(appContext) }

	private val packageChanges by lazy {
		PackageChangesSource(appContext).changes.shareIn(appScope, SharingStarted.WhileSubscribed())
	}

	val appsRepository: AppsRepository by lazy {
		PackageManagerAppsRepository(appContext, packageChanges, appScope, crashReporter)
	}

	val apkFilesRepository: ApkFilesRepository by lazy { FileApkFilesRepository(appContext, appsRepository) }

	/** @param activityContext context able to start activities (an Activity). */
	fun appActions(activityContext: Context): AppActions =
		AndroidAppActions(activityContext, config.market, crashReporter)

	fun appListViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
		initializer { AppListViewModel(appsRepository, settings, contentPolicy) }
	}

	fun appDetailsViewModelFactory(packageName: String): ViewModelProvider.Factory = viewModelFactory {
		initializer { AppDetailsViewModel(packageName, appsRepository) }
	}

	fun apkFilesViewModelFactory(packageName: String): ViewModelProvider.Factory = viewModelFactory {
		initializer { ApkFilesViewModel(packageName, apkFilesRepository, crashReporter) }
	}
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }

val LocalAppActions = staticCompositionLocalOf<AppActions> { error("AppActions not provided") }

/** Implemented by the Application class of every app module. */
interface AppContainerOwner {
	val container: AppContainer
}

val Context.appContainer: AppContainer
	get() = (applicationContext as AppContainerOwner).container
