package com.wt.apkinfo.core.ui.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.model.ThemeMode
import com.wt.apkinfo.core.domain.repository.ThemeSettingsRepository
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.text.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@Immutable
data class ThemeOptionUi(val mode: ThemeMode, val label: UiText)

@Immutable
data class AboutUi(val versionName: String, val authorUrl: String)

/** App-wide settings and information: theme, "About" dialog. */
@HiltViewModel
class AppSettingsViewModel @Inject constructor(
	private val themeSettings: ThemeSettingsRepository,
	config: AppConfig,
) : ViewModel() {

	val themeMode: StateFlow<ThemeMode> = themeSettings.themeMode

	val themeOptions: List<ThemeOptionUi> = ThemeMode.entries.map { ThemeOptionUi(it, it.label) }

	val about = AboutUi(versionName = config.versionName, authorUrl = AUTHOR_URL)

	fun setThemeMode(mode: ThemeMode) = themeSettings.setThemeMode(mode)

	private val ThemeMode.label: UiText
		get() = UiText.res(
			when (this) {
				ThemeMode.SYSTEM -> R.string.theme_system
				ThemeMode.LIGHT -> R.string.theme_light
				ThemeMode.DARK -> R.string.theme_dark
			}
		)

	private companion object {
		const val AUTHOR_URL = "https://twitter.com/kenumir"
	}
}
