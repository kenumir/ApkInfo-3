package com.wt.apkinfo.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import com.wt.apkinfo.core.di.appContainer
import com.wt.apkinfo.core.ui.icons.LocalAppIconLoader
import com.wt.apkinfo.core.ui.platform.ProvidePlatformActions
import com.wt.apkinfo.tv.ui.TvNavigation
import com.wt.apkinfo.tv.ui.theme.ApkInfoTvTheme

class TvActivity : ComponentActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		setTheme(R.style.Theme_ApkInfoTv)
		super.onCreate(savedInstanceState)
		val container = appContainer

		setContent {
			ProvidePlatformActions(remember { container.platformActions(this) }) {
				CompositionLocalProvider(LocalAppIconLoader provides container.iconLoader) {
					ApkInfoTvTheme {
						Surface(
							shape = RectangleShape,
							colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
							modifier = Modifier.fillMaxSize(),
						) {
							TvNavigation(
								viewModelFactories = container,
								settingsViewModel = viewModel(factory = container.appSettings()),
							)
						}
					}
				}
			}
		}
	}
}
