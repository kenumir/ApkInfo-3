package com.wt.apkinfo.core.ui.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import com.wt.apkinfo.core.ui.text.UiText
import com.wt.apkinfo.core.ui.text.asString

/** Everything the details screen shows, already formatted. */
@Immutable
data class AppDetailsUi(
	val packageName: String,
	val name: String,
	val versionName: String?,
	/** Cache key for the icon (changes after the app is updated). */
	val iconVersion: Long,
	/** "System" / "Debug" badge on the icon. */
	val badge: UiText?,
	val canLaunch: Boolean,
	val properties: List<PropertyUi>,
	val sections: List<DetailSectionUi>,
	val clipboardText: String,
)

@Immutable
data class PropertyUi(val label: UiText, val value: UiText)

/** "More info" entry, e.g. "Permissions (12)", opening a list of [rows]. */
@Immutable
data class DetailSectionUi(val id: String, val title: UiText, val rows: List<DetailRowUi>)

/** Row with an optional small [caption] above the main [value] and an optional [extra] line below. */
@Immutable
data class DetailRowUi(val value: UiText, val caption: UiText? = null, val extra: UiText? = null)

/** Text copied to the clipboard when a row is tapped (same format as v2). */
@Composable
@ReadOnlyComposable
fun DetailRowUi.clipboardText(): String =
	listOfNotNull(caption?.asString(), value.asString(), extra?.asString()).joinToString(" - ")
