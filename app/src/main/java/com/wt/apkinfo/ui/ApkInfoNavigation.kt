package com.wt.apkinfo.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.wt.apkinfo.core.ui.apk.ApkFilesViewModel
import com.wt.apkinfo.core.ui.details.AppDetailsViewModel
import com.wt.apkinfo.core.ui.navigation.pop
import com.wt.apkinfo.core.ui.navigation.rememberSaveableBackStack
import com.wt.apkinfo.ui.apk.ApkFilesScreen
import com.wt.apkinfo.ui.details.AppDetailsScreen
import com.wt.apkinfo.ui.list.AppListScreen

/** Mobile destinations. */
sealed interface Route {
	data object AppList : Route
	data class AppDetails(val packageName: String) : Route
	/** Only in builds distributed outside Google Play. */
	data class ApkFiles(val packageName: String) : Route

	companion object {
		fun encode(route: Route): String = when (route) {
			AppList -> "list"
			is AppDetails -> DETAILS + route.packageName
			is ApkFiles -> APK_FILES + route.packageName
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

/**
 * Each entry creates its ViewModel (scoped to the entry by the ViewModel store decorator)
 * and hands it to the screen - screens never look up dependencies themselves.
 */
@Composable
fun ApkInfoNavigation(
	apkExportEnabled: Boolean,
	onThemeClick: () -> Unit,
	onAboutClick: () -> Unit,
) {
	val backStack = rememberSaveableBackStack<Route>(Route.AppList, Route::encode, Route::decode)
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
				AppListScreen(
					viewModel = hiltViewModel(),
					onAppClick = { backStack.add(Route.AppDetails(it)) },
					onThemeClick = onThemeClick,
					onAboutClick = onAboutClick,
				)
			}
			entry<Route.AppDetails> { route ->
				AppDetailsScreen(
					viewModel = hiltViewModel<AppDetailsViewModel, AppDetailsViewModel.Factory> { it.create(route.packageName) },
					onBack = pop,
					onShowApkFiles = if (apkExportEnabled) {
						{ backStack.add(Route.ApkFiles(route.packageName)) }
					} else {
						null
					},
				)
			}
			entry<Route.ApkFiles> { route ->
				ApkFilesScreen(
					viewModel = hiltViewModel<ApkFilesViewModel, ApkFilesViewModel.Factory> { it.create(route.packageName) },
					onBack = pop,
				)
			}
		},
	)
}
