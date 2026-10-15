package com.wt.apkinfo.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.wt.apkinfo.BuildConfig
import com.wt.apkinfo.core.ui.Route
import com.wt.apkinfo.core.ui.pop
import com.wt.apkinfo.core.ui.rememberRouteBackStack
import com.wt.apkinfo.ui.apk.ApkFilesScreen
import com.wt.apkinfo.ui.details.AppDetailsScreen
import com.wt.apkinfo.ui.list.AppListScreen

@Composable
fun ApkInfoNavigation() {
	val backStack = rememberRouteBackStack()
	val pop: () -> Unit = { backStack.pop() }

	NavDisplay(
		backStack = backStack,
		onBack = pop,
		entryDecorators = listOf(
			rememberSaveableStateHolderNavEntryDecorator(),
			rememberViewModelStoreNavEntryDecorator(),
		),
		transitionSpec = {
			slideInHorizontally { it } togetherWith slideOutHorizontally { -it / 3 }
		},
		popTransitionSpec = {
			slideInHorizontally { -it / 3 } togetherWith slideOutHorizontally { it }
		},
		predictivePopTransitionSpec = {
			slideInHorizontally { -it / 3 } togetherWith slideOutHorizontally { it }
		},
		entryProvider = entryProvider {
			entry<Route.AppList> {
				AppListScreen(onAppClick = { backStack.add(Route.AppDetails(it)) })
			}
			entry<Route.AppDetails> { route ->
				AppDetailsScreen(
					packageName = route.packageName,
					onBack = pop,
					onShowApkFiles = if (BuildConfig.FEATURE_APK_EXPORT) {
						{ backStack.add(Route.ApkFiles(route.packageName)) }
					} else {
						null
					},
				)
			}
			entry<Route.ApkFiles> { route ->
				ApkFilesScreen(packageName = route.packageName, onBack = pop)
			}
		},
	)
}
