package com.wt.apkinfo.ui.apk

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.di.LocalAppActions
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.model.ApkFile
import com.wt.apkinfo.core.ui.ApkFilesViewModel
import com.wt.apkinfo.core.ui.Formatters
import java.io.File

private const val MIME_APK = "application/vnd.android.package-archive"
private const val MIME_ZIP = "application/zip"

/** APK files of a package (base + splits) with sharing - only in builds distributed outside Google Play. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkFilesScreen(packageName: String, onBack: () -> Unit) {
	val container = LocalAppContainer.current
	val viewModel: ApkFilesViewModel = viewModel(factory = container.apkFilesViewModelFactory(packageName))
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	val actions = LocalAppActions.current
	val context = LocalContext.current

	LaunchedEffect(state.archive) {
		state.archive?.let {
			actions.shareFile(it, MIME_ZIP)
			viewModel.onArchiveShared()
		}
	}
	LaunchedEffect(state.error) {
		state.error?.let {
			Toast.makeText(context, it, Toast.LENGTH_LONG).show()
			viewModel.onErrorShown()
		}
	}

	Scaffold(
		containerColor = MaterialTheme.colorScheme.background,
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.apk_list)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(painterResource(R.drawable.ic_arrow_back_white_24dp), stringResource(R.string.back))
					}
				},
				actions = {
					when {
						state.isArchiving -> Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
							CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
						}
						state.files.isNotEmpty() -> IconButton(onClick = viewModel::createArchive) {
							Icon(painterResource(R.drawable.archive_arrow_down), stringResource(R.string.share_as_zip))
						}
					}
				},
				colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
			)
		},
	) { padding ->
		if (state.isLoading) {
			Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
				CircularProgressIndicator()
			}
		} else {
			LazyColumn(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())) {
				items(state.files, key = { it.path }) { file ->
					ApkFileRow(file = file, onClick = { actions.shareFile(File(file.path), MIME_APK) })
				}
			}
		}
	}
}

@Composable
private fun ApkFileRow(file: ApkFile, onClick: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable(onClick = onClick)
			.padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Column(Modifier.weight(1f)) {
			Text(file.name, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
			Text(
				text = Formatters.fileSize(file.size),
				fontSize = 12.sp,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(top = 2.dp),
			)
		}
		Icon(
			painter = painterResource(R.drawable.ic_baseline_get_app_24),
			contentDescription = null,
			tint = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(start = 16.dp).size(24.dp),
		)
	}
}
