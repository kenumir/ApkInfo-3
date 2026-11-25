package com.wt.apkinfo.core.di

import android.content.Context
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
import com.wt.apkinfo.core.domain.repository.FilterSettingsRepository
import com.wt.apkinfo.core.domain.repository.InstalledAppsRepository
import com.wt.apkinfo.core.domain.repository.ThemeSettingsRepository
import com.wt.apkinfo.core.ui.icons.AppIconLoader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import javax.inject.Qualifier
import javax.inject.Singleton

/** Scope living as long as the process - for work that must outlive any screen. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/** Package names of apps that were installed, updated or removed. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class PackageChanges

/**
 * Composition root - the one place that knows the concrete implementations.
 * :core:data stays free of DI annotations, so every binding is declared here.
 * Singletons are created on first use, so the cold start builds only what the first screen needs.
 * [AppConfig] is provided by each app module.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AppModule {

	@Provides
	@Singleton
	@ApplicationScope
	fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

	@Provides
	@Singleton
	fun crashReporter(@ApplicationContext context: Context, config: AppConfig): CrashReporter =
		BugsnagCrashReporter(context, config)

	@Provides
	@Singleton
	fun iconLoader(@ApplicationContext context: Context): AppIconLoader = AppIconLoader(context)

	@Provides
	@Singleton
	fun settings(@ApplicationContext context: Context): SharedPrefsSettingsRepository =
		SharedPrefsSettingsRepository(
			context.getSharedPreferences(SharedPrefsSettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
		)

	@Provides
	fun filterSettings(settings: SharedPrefsSettingsRepository): FilterSettingsRepository = settings

	@Provides
	fun themeSettings(settings: SharedPrefsSettingsRepository): ThemeSettingsRepository = settings

	@Provides
	fun contentPolicy(): ContentPolicy = LocaleContentPolicy()

	@Provides
	@Singleton
	@PackageChanges
	fun packageChanges(
		@ApplicationContext context: Context,
		@ApplicationScope scope: CoroutineScope,
	): Flow<String> = PackageChangesSource(context).changes.shareIn(scope, SharingStarted.WhileSubscribed())

	@Provides
	@Singleton
	fun installedAppsRepository(
		@ApplicationContext context: Context,
		@PackageChanges packageChanges: Flow<String>,
		@ApplicationScope scope: CoroutineScope,
		crashReporter: CrashReporter,
	): InstalledAppsRepository = PackageManagerInstalledAppsRepository(context, packageChanges, scope, crashReporter)

	@Provides
	@Singleton
	fun appDetailsRepository(
		@ApplicationContext context: Context,
		@PackageChanges packageChanges: Flow<String>,
		crashReporter: CrashReporter,
	): AppDetailsRepository = PackageManagerAppDetailsRepository(
		context = context,
		packageChanges = packageChanges,
		componentsReader = PackageComponentsReader(context, crashReporter),
		certificateReader = SigningCertificateReader(context),
		crashReporter = crashReporter,
	)

	@Provides
	@Singleton
	fun apkFilesRepository(
		@ApplicationContext context: Context,
		appDetailsRepository: AppDetailsRepository,
	): ApkFilesRepository = FileApkFilesRepository(context, appDetailsRepository)
}
