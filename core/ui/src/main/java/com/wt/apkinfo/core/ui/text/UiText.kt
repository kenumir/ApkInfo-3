package com.wt.apkinfo.core.ui.text

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

/**
 * Text prepared by a ViewModel without access to Android resources;
 * resolved to a string only in the UI. Format arguments may be [UiText] themselves.
 */
@Immutable
sealed interface UiText {
	data class Plain(val value: String) : UiText
	data class Res(@param:StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

	companion object {
		fun res(@StringRes id: Int, vararg args: Any): UiText = Res(id, args.toList())
	}
}

fun UiText.asString(resources: Resources): String = when (this) {
	is UiText.Plain -> value
	is UiText.Res -> if (args.isEmpty()) {
		resources.getString(id)
	} else {
		resources.getString(id, *args.map { if (it is UiText) it.asString(resources) else it }.toTypedArray())
	}
}

@Composable
@ReadOnlyComposable
fun UiText.asString(): String = asString(LocalContext.current.resources)
