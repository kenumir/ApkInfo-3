package com.wt.apkinfo.core.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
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

@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel internal constructor(
	packageName: String,
	repository: AppDetailsRepository,
	mapper: AppDetailsUiMapper,
) : ViewModel() {

	@AssistedInject
	constructor(
		@Assisted packageName: String,
		repository: AppDetailsRepository,
	) : this(packageName, repository, AppDetailsUiMapper())

	@AssistedFactory
	interface Factory {
		fun create(packageName: String): AppDetailsViewModel
	}

	val uiState: StateFlow<AppDetailsUiState> = repository.observeAppDetails(packageName)
		.map { details -> details?.let { AppDetailsUiState.Success(mapper.map(it)) } ?: AppDetailsUiState.NotFound }
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppDetailsUiState.Loading)
}
