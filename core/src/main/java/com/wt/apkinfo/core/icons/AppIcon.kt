package com.wt.apkinfo.core.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

val LocalAppIconLoader = staticCompositionLocalOf<AppIconLoader> {
	error("AppIconLoader not provided")
}

/**
 * Icon of an installed application.
 * @param version cache key component, e.g. last update time, so updated apps get a fresh icon.
 */
@Composable
fun AppIcon(
	packageName: String,
	size: Dp,
	modifier: Modifier = Modifier,
	version: Long = 0L,
) {
	val loader = LocalAppIconLoader.current
	val sizePx = with(LocalDensity.current) { size.roundToPx() }
	val bitmap by produceState(loader.cached(packageName, sizePx, version), packageName, sizePx, version) {
		if (value == null) value = loader.load(packageName, sizePx, version)
	}
	Box(modifier.size(size)) {
		bitmap?.let { Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxSize()) }
	}
}
