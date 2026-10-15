package com.wt.apkinfo.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

private val TvColors = darkColorScheme(
	primary = Color(0xFF4FD8EB),
	onPrimary = Color(0xFF00363D),
	tertiary = Color(0xFFBAC6EA),
	background = Color(0xFF101214),
	surface = Color(0xFF1B1E21),
)

/** Brand color of the app (launcher icon background), used for small accents and badges. */
val BrandColor = Color(0xFFFF3D00)

/** TV is always dark - no theme switching like on mobile. */
@Composable
fun ApkInfoTvTheme(content: @Composable () -> Unit) {
	MaterialTheme(colorScheme = TvColors, content = content)
}
