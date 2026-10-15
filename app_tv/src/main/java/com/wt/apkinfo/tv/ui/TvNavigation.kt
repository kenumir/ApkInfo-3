package com.wt.apkinfo.tv.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.wt.apkinfo.core.ui.Route
import com.wt.apkinfo.core.ui.pop
import com.wt.apkinfo.core.ui.rememberRouteBackStack
import com.wt.apkinfo.tv.ui.details.TvAppDetailsScreen
import com.wt.apkinfo.tv.ui.list.TvAppListScreen

@Composable
fun TvNavigation() {
	val backStack = rememberRouteBackStack()
	val pop: () -> Unit = { backStack.pop() }

	NavDisplay(
		backStack = backStack,
		onBack = pop,
		entryDecorators = listOf(
			rememberSaveableStateHolderNavEntryDecorator(),
			rememberViewModelStoreNavEntryDecorator(),
		),
		transitionSpec = { fadeIn() togetherWith fadeOut() },
		popTransitionSpec = { fadeIn() togetherWith fadeOut() },
		entryProvider = entryProvider {
			entry<Route.AppList> {
				TvAppListScreen(onAppClick = { backStack.add(Route.AppDetails(it)) })
			}
			entry<Route.AppDetails> { route ->
				TvAppDetailsScreen(packageName = route.packageName, onBack = pop)
			}
			// APK sharing is not offered on TV.
			entry<Route.ApkFiles> { LaunchedEffect(Unit) { pop() } }
		},
	)
}
