package com.wt.apkinfo.core.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface AppDetailsUiState {
	data object Loading : AppDetailsUiState
	data class Success(val details: AppDetailsUi) : AppDetailsUiState
	/** Package is not installed (e.g. it was just uninstalled) - the screen should close. */
	data object NotFound : AppDetailsUiState
}

class AppDetailsViewModel(
	packageName: String,
	repository: AppDetailsRepository,
	mapper: AppDetailsUiMapper = AppDetailsUiMapper(),
) : ViewModel() {

	val uiState: StateFlow<AppDetailsUiState> = repository.observeAppDetails(packageName)
		.map { details -> details?.let { AppDetailsUiState.Success(mapper.map(it)) } ?: AppDetailsUiState.NotFound }
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppDetailsUiState.Loading)
}
