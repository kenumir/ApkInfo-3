package com.wt.apkinfo.tv.ui.details

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import com.wt.apkinfo.core.domain.platform.AppLauncher
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.details.AppDetailsUi
import com.wt.apkinfo.core.ui.details.AppDetailsUiState
import com.wt.apkinfo.core.ui.details.AppDetailsViewModel
import com.wt.apkinfo.core.ui.details.DetailSectionUi
import com.wt.apkinfo.core.ui.icons.AppIcon
import com.wt.apkinfo.core.ui.platform.LocalAppLauncher
import com.wt.apkinfo.core.ui.text.asString
import com.wt.apkinfo.tv.ui.common.TvFocusScaleRoom
import com.wt.apkinfo.tv.ui.common.TvListDialog
import com.wt.apkinfo.tv.ui.common.TvScreenPadding
import com.wt.apkinfo.tv.ui.common.TvSectionLabel
import com.wt.apkinfo.tv.ui.common.rememberInitialFocus
import com.wt.apkinfo.tv.ui.theme.BrandColor

@Composable
fun TvAppDetailsScreen(viewModel: AppDetailsViewModel, onBack: () -> Unit) {
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	when (val current = state) {
		AppDetailsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
			Text(stringResource(R.string.common_loading), style = MaterialTheme.typography.bodyLarge)
		}
		AppDetailsUiState.NotFound -> LaunchedEffect(Unit) { onBack() }
		is AppDetailsUiState.Success -> TvAppDetailsContent(current.details, LocalAppLauncher.current)
	}
}

/**
 * TV details: app header and actions on the left, properties and "More info" sections on the right.
 * Copy / share actions from mobile are left out - they make no sense with a remote.
 */
@Composable
fun TvAppDetailsContent(details: AppDetailsUi, launcher: AppLauncher) {
	var openSectionId by rememberSaveable { mutableStateOf<String?>(null) }
	Row(
		Modifier
			.fillMaxSize()
			.padding(TvScreenPadding)
	) {
		HeaderPanel(details, launcher, Modifier.width(320.dp))
		Spacer(Modifier.width(32.dp))
		InfoList(details, onSectionClick = { openSectionId = it.id }, modifier = Modifier.weight(1f))
	}
	details.sections.firstOrNull { it.id == openSectionId }?.let { section ->
		TvListDialog(title = section.title.asString(), onDismiss = { openSectionId = null }, width = 720.dp) {
			items(section.rows) { row ->
				ListItem(
					selected = false,
					onClick = {},
					overlineContent = row.caption?.let { { Text(it.asString()) } },
					headlineContent = { Text(row.value.asString()) },
					supportingContent = row.extra?.let { { Text(it.asString()) } },
				)
			}
		}
	}
}

@Composable
private fun HeaderPanel(details: AppDetailsUi, launcher: AppLauncher, modifier: Modifier = Modifier) {
	val firstAction = rememberInitialFocus()

	Column(
		modifier = modifier
			.verticalScroll(rememberScrollState())
			// The scroll container clips vertically - leave room for the focused (scaled up) button.
			.padding(vertical = TvFocusScaleRoom),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Box(Modifier.size(104.dp)) {
			AppIcon(
				packageName = details.packageName,
				size = 96.dp,
				version = details.iconVersion,
				modifier = Modifier.align(Alignment.Center),
			)
			details.badge?.let { badge ->
				Text(
					text = badge.asString().uppercase(),
					fontSize = 10.sp,
					color = Color.White,
					modifier = Modifier
						.align(Alignment.BottomEnd)
						.background(BrandColor, RoundedCornerShape(5.dp))
						.padding(horizontal = 6.dp, vertical = 2.dp),
				)
			}
		}
		Text(
			text = details.name,
			style = MaterialTheme.typography.headlineSmall,
			textAlign = TextAlign.Center,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.padding(top = 16.dp),
		)
		Text(
			text = details.packageName,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
			modifier = Modifier.padding(top = 4.dp),
		)
		details.versionName?.let {
			Text(
				text = it,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier.padding(top = 2.dp),
			)
		}

		Column(
			verticalArrangement = Arrangement.spacedBy(8.dp),
			modifier = Modifier
				.padding(top = 24.dp)
				.fillMaxWidth(),
		) {
			if (details.canLaunch) {
				Button(
					onClick = { launcher.launch(details.packageName, preferLeanback = true) },
					modifier = Modifier.fillMaxWidth().then(firstAction.modifier),
				) { ActionContent(R.drawable.ic_launch_action, stringResource(R.string.details_action_launch)) }
			}
			OutlinedButton(
				onClick = { launcher.openSystemDetails(details.packageName) },
				modifier = Modifier.fillMaxWidth().then(if (details.canLaunch) Modifier else firstAction.modifier),
			) { ActionContent(R.drawable.ic_info_outline_action, stringResource(R.string.details_action_app_info)) }
			OutlinedButton(
				onClick = { launcher.uninstall(details.packageName) },
				modifier = Modifier.fillMaxWidth(),
			) { ActionContent(R.drawable.outline_delete, stringResource(R.string.details_action_uninstall)) }
			OutlinedButton(
				onClick = { launcher.openInStore(details.packageName) },
				modifier = Modifier.fillMaxWidth(),
			) { ActionContent(R.drawable.ic_search_suggest, stringResource(R.string.details_action_find_in_store)) }
		}
	}
}

@Composable
private fun ActionContent(@DrawableRes icon: Int, label: String) {
	Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
	Spacer(Modifier.width(ButtonDefaults.IconSpacing))
	Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun InfoList(details: AppDetailsUi, onSectionClick: (DetailSectionUi) -> Unit, modifier: Modifier = Modifier) {
	LazyColumn(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(4.dp),
		contentPadding = PaddingValues(vertical = TvFocusScaleRoom),
	) {
		item { TvSectionLabel(stringResource(R.string.details_properties_header), Modifier.padding(top = 0.dp)) }
		items(details.properties) { property ->
			// Focusable (no action) so the D-pad can scroll through the list.
			ListItem(
				selected = false,
				onClick = {},
				overlineContent = { Text(property.label.asString()) },
				headlineContent = { Text(property.value.asString()) },
			)
		}
		item { TvSectionLabel(stringResource(R.string.details_more_info_header)) }
		items(details.sections, key = { it.id }) { section ->
			ListItem(
				selected = false,
				onClick = { onSectionClick(section) },
				headlineContent = { Text(section.title.asString()) },
				trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null) },
			)
		}
	}
}
