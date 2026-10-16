package com.wt.apkinfo

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wt.apkinfo.core.di.appContainer
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.ui.icons.LocalAppIconLoader
import com.wt.apkinfo.core.ui.platform.ProvidePlatformActions
import com.wt.apkinfo.core.ui.settings.AppSettingsViewModel
import com.wt.apkinfo.ui.ApkInfoApp
import com.wt.apkinfo.ui.theme.ApkInfoTheme

class MainActivity : ComponentActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		setTheme(R.style.Theme_ApkInfo)
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		val container = appContainer

		setContent {
			val settingsViewModel: AppSettingsViewModel = viewModel(factory = container.appSettings())
			val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
			val darkTheme = when (themeMode) {
				ThemeMode.SYSTEM -> isSystemInDarkTheme()
				ThemeMode.LIGHT -> false
				ThemeMode.DARK -> true
			}

			LaunchedEffect(themeMode) { applyAppNightMode(themeMode) }
			DisposableEffect(darkTheme) {
				enableEdgeToEdge(
					statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
					navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
				)
				onDispose { }
			}

			ProvidePlatformActions(remember { container.platformActions(this) }) {
				CompositionLocalProvider(LocalAppIconLoader provides container.iconLoader) {
					ApkInfoTheme(darkTheme = darkTheme) {
						ApkInfoApp(
							viewModelFactories = container,
							settingsViewModel = settingsViewModel,
							apkExportEnabled = BuildConfig.FEATURE_APK_EXPORT,
						)
					}
				}
			}
		}
	}

	/**
	 * Android 12+ keeps the app-level night mode in the system, so the splash screen
	 * and window background match the theme chosen in the app.
	 */
	private fun applyAppNightMode(mode: ThemeMode) {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
		val nightMode = when (mode) {
			ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
			ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
			ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
		}
		// Idempotent - the system recreates the activity only when the value really changes.
		getSystemService(UiModeManager::class.java).setApplicationNightMode(nightMode)
	}
}
