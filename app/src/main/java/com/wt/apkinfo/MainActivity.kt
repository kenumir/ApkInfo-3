package com.wt.apkinfo

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wt.apkinfo.core.di.LocalAppActions
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.di.appContainer
import com.wt.apkinfo.core.icons.LocalAppIconLoader
import com.wt.apkinfo.core.model.ThemeMode
import com.wt.apkinfo.ui.ApkInfoNavigation
import com.wt.apkinfo.ui.theme.ApkInfoTheme

class MainActivity : ComponentActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		setTheme(R.style.Theme_ApkInfo)
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		val container = appContainer

		setContent {
			val themeMode by container.settings.themeMode.collectAsStateWithLifecycle()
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

			CompositionLocalProvider(
				LocalAppContainer provides container,
				LocalAppIconLoader provides container.iconLoader,
				LocalAppActions provides remember { container.appActions(this) },
			) {
				ApkInfoTheme(darkTheme = darkTheme) {
					Box(Modifier.fillMaxSize()) {
						ApkInfoNavigation()
						// Translucent bar behind 3-button navigation (tappable insets are 0 with gestures).
						Spacer(
							Modifier
								.align(Alignment.BottomCenter)
								.fillMaxWidth()
								.windowInsetsBottomHeight(WindowInsets.tappableElement)
								.background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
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
