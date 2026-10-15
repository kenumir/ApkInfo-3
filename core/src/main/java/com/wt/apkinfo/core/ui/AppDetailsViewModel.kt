package com.wt.apkinfo.core.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.AppsRepository
import com.wt.apkinfo.core.model.AppDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

sealed interface AppDetailsUiState {
	data object Loading : AppDetailsUiState
	data class Success(val details: AppDetails) : AppDetailsUiState
	/** Package is not installed (e.g. it was just uninstalled) - the screen should close. */
	data object NotFound : AppDetailsUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsViewModel(
	val packageName: String,
	appsRepository: AppsRepository,
) : ViewModel() {

	val uiState: StateFlow<AppDetailsUiState> = appsRepository.packageChanges
		.filter { it == packageName }
		.onStart { emit(packageName) }
		.mapLatest { pkg ->
			appsRepository.getAppDetails(pkg)?.let { AppDetailsUiState.Success(it) } ?: AppDetailsUiState.NotFound
		}
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppDetailsUiState.Loading)
}
