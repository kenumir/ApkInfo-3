package com.wt.apkinfo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList

/** Navigation destinations shared by the mobile and TV apps. */
sealed interface Route {
	data object AppList : Route
	data class AppDetails(val packageName: String) : Route
	/** Mobile only - APK files of a package (builds distributed outside Google Play). */
	data class ApkFiles(val packageName: String) : Route

	companion object {
		fun encode(route: Route): String = when (route) {
			AppList -> "list"
			is AppDetails -> "$DETAILS${route.packageName}"
			is ApkFiles -> "$APK_FILES${route.packageName}"
		}

		fun decode(value: String): Route = when {
			value.startsWith(DETAILS) -> AppDetails(value.removePrefix(DETAILS))
			value.startsWith(APK_FILES) -> ApkFiles(value.removePrefix(APK_FILES))
			else -> AppList
		}

		private const val DETAILS = "details:"
		private const val APK_FILES = "apk:"
	}
}

private val BackStackSaver = listSaver<SnapshotStateList<Route>, String>(
	save = { stack -> stack.map(Route::encode) },
	restore = { saved -> saved.map(Route::decode).toMutableStateList() },
)

/** Back stack that survives configuration changes and process death. */
@Composable
fun rememberRouteBackStack(): SnapshotStateList<Route> =
	rememberSaveable(saver = BackStackSaver) { listOf<Route>(Route.AppList).toMutableStateList() }

fun SnapshotStateList<Route>.pop() {
	if (size > 1) removeAt(lastIndex)
}
