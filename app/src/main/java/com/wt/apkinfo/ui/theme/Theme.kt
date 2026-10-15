package com.wt.apkinfo.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
	primary = Color(0xFF006874),
	tertiary = Color(0xFF525E7D),
	background = Color.White,
	surface = Color.White,
)

private val DarkColors = darkColorScheme(
	primary = Color(0xFF4FD8EB),
	tertiary = Color(0xFFBAC6EA),
	background = Color(0xFF121212),
	surface = Color(0xFF121212),
)

/** Colors of the v2 design that do not follow the dynamic Material palette. */
@Immutable
data class ExtraColors(
	val searchBar: Color,
	val filterChip: Color,
	val filterChipContent: Color,
	val filterDivider: Color,
	val badge: Color,
	val dateText: Color,
)

private val LightExtraColors = ExtraColors(
	searchBar = Color(0xFFECEFF4),
	filterChip = Color(0xFFE6F3EF),
	filterChipContent = Color(0xFF056449),
	filterDivider = Color(0xFFC7C7C7),
	badge = Color(0xFFB32A00),
	dateText = Color(0xFF938F99),
)

private val DarkExtraColors = ExtraColors(
	searchBar = Color(0xFF2B2D32),
	filterChip = Color(0xFF013D2C),
	filterChipContent = Color(0xFFE6E1E5),
	filterDivider = Color(0xFF5E5E5E),
	badge = Color(0xFFB32A00),
	dateText = Color(0xFF938F99),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

@Composable
fun ApkInfoTheme(
	darkTheme: Boolean,
	content: @Composable () -> Unit,
) {
	val colorScheme = when {
		Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
			val context = LocalContext.current
			if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
		}
		darkTheme -> DarkColors
		else -> LightColors
	}
	CompositionLocalProvider(LocalExtraColors provides if (darkTheme) DarkExtraColors else LightExtraColors) {
		MaterialTheme(colorScheme = colorScheme, content = content)
	}
}
