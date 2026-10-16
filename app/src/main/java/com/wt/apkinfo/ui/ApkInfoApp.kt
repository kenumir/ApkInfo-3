package com.wt.apkinfo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wt.apkinfo.core.ui.ViewModelFactories
import com.wt.apkinfo.core.ui.platform.LocalUrlOpener
import com.wt.apkinfo.core.ui.settings.AppSettingsViewModel
import com.wt.apkinfo.ui.list.AboutDialog
import com.wt.apkinfo.ui.list.ThemeDialog

/** Root of the mobile UI: navigation plus app-wide dialogs (theme, about). */
@Composable
fun ApkInfoApp(
	viewModelFactories: ViewModelFactories,
	settingsViewModel: AppSettingsViewModel,
	apkExportEnabled: Boolean,
) {
	var showThemeDialog by rememberSaveable { mutableStateOf(false) }
	var showAboutDialog by rememberSaveable { mutableStateOf(false) }

	Box(Modifier.fillMaxSize()) {
		ApkInfoNavigation(
			viewModelFactories = viewModelFactories,
			apkExportEnabled = apkExportEnabled,
			onThemeClick = { showThemeDialog = true },
			onAboutClick = { showAboutDialog = true },
		)
		// Translucent bar behind 3-button navigation (tappable insets are 0 with gestures).
		Spacer(
			Modifier
				.align(Alignment.BottomCenter)
				.fillMaxWidth()
				.windowInsetsBottomHeight(WindowInsets.tappableElement)
				.background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
		)
	}

	if (showThemeDialog) {
		val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
		ThemeDialog(
			options = settingsViewModel.themeOptions,
			current = themeMode,
			onSelect = {
				settingsViewModel.setThemeMode(it)
				showThemeDialog = false
			},
			onDismiss = { showThemeDialog = false },
		)
	}
	if (showAboutDialog) {
		val urlOpener = LocalUrlOpener.current
		val about = settingsViewModel.about
		AboutDialog(
			about = about,
			onOpenAuthor = {
				showAboutDialog = false
				urlOpener.openUrl(about.authorUrl)
			},
			onDismiss = { showAboutDialog = false },
		)
	}
}
