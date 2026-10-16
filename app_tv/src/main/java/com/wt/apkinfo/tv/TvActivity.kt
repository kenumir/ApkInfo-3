package com.wt.apkinfo.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import com.wt.apkinfo.core.domain.model.AppConfig
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.ui.icons.AppIconLoader
import com.wt.apkinfo.core.ui.icons.LocalAppIconLoader
import com.wt.apkinfo.core.ui.platform.PlatformActions
import com.wt.apkinfo.core.ui.platform.ProvidePlatformActions
import com.wt.apkinfo.tv.ui.TvNavigation
import com.wt.apkinfo.tv.ui.theme.ApkInfoTvTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TvActivity : ComponentActivity() {

	@Inject lateinit var config: AppConfig
	@Inject lateinit var crashReporter: CrashReporter
	@Inject lateinit var iconLoader: AppIconLoader

	override fun onCreate(savedInstanceState: Bundle?) {
		setTheme(R.style.Theme_ApkInfoTv)
		super.onCreate(savedInstanceState)

		setContent {
			ProvidePlatformActions(remember { PlatformActions.create(this, config.market, crashReporter) }) {
				CompositionLocalProvider(LocalAppIconLoader provides iconLoader) {
					ApkInfoTvTheme {
						Surface(
							shape = RectangleShape,
							colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
							modifier = Modifier.fillMaxSize(),
						) {
							TvNavigation(settingsViewModel = hiltViewModel())
						}
					}
				}
			}
		}
	}
}
