package com.wt.apkinfo.core.ui.apk

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wt.apkinfo.core.domain.model.ApkFile
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.repository.ApkFilesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

@Immutable
data class ApkFilesUiState(
	val isLoading: Boolean = true,
	val files: List<ApkFile> = emptyList(),
	val isArchiving: Boolean = false,
	/** Ready archive waiting to be shared; consume with [ApkFilesViewModel.onArchiveShared]. */
	val archive: File? = null,
	val error: String? = null,
)

@HiltViewModel(assistedFactory = ApkFilesViewModel.Factory::class)
class ApkFilesViewModel @AssistedInject constructor(
	@Assisted private val packageName: String,
	private val repository: ApkFilesRepository,
	private val crashReporter: CrashReporter,
) : ViewModel() {

	@AssistedFactory
	interface Factory {
		fun create(packageName: String): ApkFilesViewModel
	}

	private val _uiState = MutableStateFlow(ApkFilesUiState())
	val uiState: StateFlow<ApkFilesUiState> = _uiState.asStateFlow()

	init {
		viewModelScope.launch {
			val files = runCatching { repository.getApkFiles(packageName) }
				.onFailure(crashReporter::logException)
				.getOrDefault(emptyList())
			_uiState.update { it.copy(isLoading = false, files = files) }
		}
	}

	fun createArchive() {
		if (_uiState.value.isArchiving) return
		_uiState.update { it.copy(isArchiving = true) }
		viewModelScope.launch {
			runCatching { repository.createZipArchive(packageName) }
				.onSuccess { file -> _uiState.update { it.copy(isArchiving = false, archive = file) } }
				.onFailure { e ->
					crashReporter.logException(e)
					_uiState.update { it.copy(isArchiving = false, error = e.message ?: e.toString()) }
				}
		}
	}

	fun onArchiveShared() = _uiState.update { it.copy(archive = null) }

	fun onErrorShown() = _uiState.update { it.copy(error = null) }
}
