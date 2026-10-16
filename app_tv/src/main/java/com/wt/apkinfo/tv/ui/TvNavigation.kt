package com.wt.apkinfo.tv.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.wt.apkinfo.core.ui.ViewModelFactories
import com.wt.apkinfo.core.ui.navigation.pop
import com.wt.apkinfo.core.ui.navigation.rememberSaveableBackStack
import com.wt.apkinfo.core.ui.settings.AppSettingsViewModel
import com.wt.apkinfo.tv.ui.details.TvAppDetailsScreen
import com.wt.apkinfo.tv.ui.list.TvAppListScreen

/** TV destinations - APK sharing is not offered on TV. */
sealed interface TvRoute {
	data object AppList : TvRoute
	data class AppDetails(val packageName: String) : TvRoute

	companion object {
		fun encode(route: TvRoute): String = when (route) {
			AppList -> "list"
			is AppDetails -> DETAILS + route.packageName
		}

		fun decode(value: String): TvRoute =
			if (value.startsWith(DETAILS)) AppDetails(value.removePrefix(DETAILS)) else AppList

		private const val DETAILS = "details:"
	}
}

@Composable
fun TvNavigation(viewModelFactories: ViewModelFactories, settingsViewModel: AppSettingsViewModel) {
	val backStack = rememberSaveableBackStack<TvRoute>(TvRoute.AppList, TvRoute::encode, TvRoute::decode)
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
			entry<TvRoute.AppList> {
				TvAppListScreen(
					viewModel = viewModel(factory = viewModelFactories.appList()),
					about = settingsViewModel.about,
					onAppClick = { backStack.add(TvRoute.AppDetails(it)) },
				)
			}
			entry<TvRoute.AppDetails> { route ->
				TvAppDetailsScreen(
					viewModel = viewModel(factory = viewModelFactories.appDetails(route.packageName)),
					onBack = pop,
				)
			}
		},
	)
}
