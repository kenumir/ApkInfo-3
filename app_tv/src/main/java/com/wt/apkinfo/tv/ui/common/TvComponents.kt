package com.wt.apkinfo.tv.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text

/** Overscan-safe padding of TV screens (5% horizontally / vertically on a 960x540dp screen). */
val TvScreenPadding = PaddingValues(horizontal = 48.dp, vertical = 27.dp)

/**
 * Space at the edges of scrollable containers: TV buttons and list items scale up when focused
 * and scroll containers clip their content, so the first / last item needs some room.
 */
val TvFocusScaleRoom = 12.dp

/** How long (in frames) a requested focus is kept - a screen transition can take it away meanwhile. */
const val FOCUS_RETRY_FRAMES = 30

/** Focus target requested when a screen opens; attach [modifier] to the element that should get it. */
@Stable
class InitialFocus internal constructor() {
	internal val requester = FocusRequester()
	internal var isFocused by mutableStateOf(false)

	val modifier: Modifier = Modifier
		.focusRequester(requester)
		.onFocusChanged { isFocused = it.isFocused }
}

/**
 * Moves the focus to the element using [InitialFocus.modifier] once the screen is shown
 * (and again whenever [key] changes).
 */
@Composable
fun rememberInitialFocus(key: Any? = Unit): InitialFocus {
	val focus = remember { InitialFocus() }
	LaunchedEffect(key) {
		repeat(FOCUS_RETRY_FRAMES) {
			withFrameNanos { }
			if (!focus.isFocused) runCatching { focus.requester.requestFocus() }
		}
	}
	return focus
}

@Composable
fun TvSectionLabel(text: String, modifier: Modifier = Modifier) {
	Text(
		text = text.uppercase(),
		style = MaterialTheme.typography.labelLarge,
		color = MaterialTheme.colorScheme.tertiary,
		modifier = modifier.padding(start = 12.dp, top = 16.dp, bottom = 8.dp),
	)
}

/** Side-panel style dialog with a title and a focusable list. */
@Composable
fun TvListDialog(
	title: String,
	onDismiss: () -> Unit,
	width: Dp = 560.dp,
	content: LazyListScope.() -> Unit,
) {
	Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(
			shape = RoundedCornerShape(16.dp),
			colors = SurfaceDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
			modifier = Modifier
				.width(width)
				.heightIn(max = 480.dp),
		) {
			Column(Modifier.padding(24.dp)) {
				Text(
					text = title,
					style = MaterialTheme.typography.headlineSmall,
					modifier = Modifier.padding(start = 12.dp, bottom = 16.dp),
				)
				LazyColumn(
					verticalArrangement = Arrangement.spacedBy(4.dp),
					contentPadding = PaddingValues(vertical = TvFocusScaleRoom),
					content = content,
				)
			}
		}
	}
}
