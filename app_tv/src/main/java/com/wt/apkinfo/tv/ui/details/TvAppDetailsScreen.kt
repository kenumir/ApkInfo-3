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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.di.LocalAppActions
import com.wt.apkinfo.core.di.LocalAppContainer
import com.wt.apkinfo.core.icons.AppIcon
import com.wt.apkinfo.core.model.AppDetails
import com.wt.apkinfo.core.model.DetailSection
import com.wt.apkinfo.core.ui.AppDetailsUiState
import com.wt.apkinfo.core.ui.AppDetailsViewModel
import com.wt.apkinfo.core.ui.Formatters
import com.wt.apkinfo.core.ui.titleRes
import com.wt.apkinfo.tv.ui.common.TvListDialog
import com.wt.apkinfo.tv.ui.common.TvScreenPadding
import com.wt.apkinfo.tv.ui.common.TvSectionLabel
import com.wt.apkinfo.tv.ui.theme.BrandColor

/**
 * TV details: app header and actions on the left, properties and "More info" sections on the right.
 * Copy / share actions from mobile are left out - they make no sense with a remote.
 */
@Composable
fun TvAppDetailsScreen(packageName: String, onBack: () -> Unit) {
	val container = LocalAppContainer.current
	val viewModel: AppDetailsViewModel = viewModel(factory = container.appDetailsViewModelFactory(packageName))
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	var openSection by rememberSaveable { mutableStateOf<DetailSection?>(null) }

	when (val current = state) {
		AppDetailsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
			Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyLarge)
		}
		AppDetailsUiState.NotFound -> LaunchedEffect(Unit) { onBack() }
		is AppDetailsUiState.Success -> {
			val details = current.details
			Row(
				Modifier
					.fillMaxSize()
					.padding(TvScreenPadding)
			) {
				HeaderPanel(details, Modifier.width(320.dp))
				Spacer(Modifier.width(32.dp))
				InfoList(details, onSectionClick = { openSection = it }, modifier = Modifier.weight(1f))
			}
			openSection?.let { section ->
				val items = details.items(section)
				TvListDialog(title = sectionTitle(section, items.size), onDismiss = { openSection = null }, width = 720.dp) {
					items(items) { item ->
						ListItem(
							selected = false,
							onClick = {},
							overlineContent = item.caption?.let { { Text(it) } },
							headlineContent = { Text(item.value) },
							supportingContent = item.extra?.let { { Text(it) } },
						)
					}
				}
			}
		}
	}
}

@Composable
private fun sectionTitle(section: DetailSection, count: Int): String =
	if (section == DetailSection.OTHER_PROPERTIES) stringResource(section.titleRes)
	else stringResource(section.titleRes, count)

@Composable
private fun HeaderPanel(details: AppDetails, modifier: Modifier = Modifier) {
	val actions = LocalAppActions.current
	val firstAction = remember { FocusRequester() }
	LaunchedEffect(Unit) { runCatching { firstAction.requestFocus() } }

	Column(
		modifier = modifier.verticalScroll(rememberScrollState()),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Box(Modifier.size(104.dp)) {
			AppIcon(
				packageName = details.packageName,
				size = 96.dp,
				version = details.lastUpdateTime,
				modifier = Modifier.align(Alignment.Center),
			)
			val badge = when {
				details.isDebuggable -> R.string.app_type_debug
				details.isSystem -> R.string.app_type_system
				else -> null
			}
			if (badge != null) {
				Text(
					text = stringResource(badge).uppercase(),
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
			val canLaunch = details.hasLeanbackLauncher || details.hasLauncher
			if (canLaunch) {
				Button(
					onClick = { actions.launch(details.packageName, preferLeanback = true) },
					modifier = Modifier.fillMaxWidth().focusRequester(firstAction),
				) { ActionContent(R.drawable.ic_launch_action, stringResource(R.string.launch)) }
			}
			OutlinedButton(
				onClick = { actions.openSystemDetails(details.packageName) },
				modifier = Modifier.fillMaxWidth().let { if (canLaunch) it else it.focusRequester(firstAction) },
			) { ActionContent(R.drawable.ic_info_outline_action, stringResource(R.string.more_info)) }
			OutlinedButton(
				onClick = { actions.uninstall(details.packageName) },
				modifier = Modifier.fillMaxWidth(),
			) { ActionContent(R.drawable.outline_delete, stringResource(R.string.action_uninstall)) }
			OutlinedButton(
				onClick = { actions.openInStore(details.packageName) },
				modifier = Modifier.fillMaxWidth(),
			) { ActionContent(R.drawable.ic_search_suggest, stringResource(R.string.find_in_market)) }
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
private fun InfoList(details: AppDetails, onSectionClick: (DetailSection) -> Unit, modifier: Modifier = Modifier) {
	val properties = listOf(
		stringResource(R.string.version_code) to details.versionCode.toString(),
		stringResource(R.string.sdk) to stringResource(R.string.details_sdk, details.minSdk, details.targetSdk),
		stringResource(R.string.time) to stringResource(
			R.string.details_time,
			Formatters.fullDate(details.firstInstallTime),
			Formatters.fullDate(details.lastUpdateTime),
		),
		stringResource(R.string.installer_package) to (details.installerPackage ?: stringResource(R.string.not_set)),
	)
	val sections = DetailSection.entries.filter { details.items(it).isNotEmpty() }
	val sectionTitles = sections.map { sectionTitle(it, details.items(it).size) }

	LazyColumn(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(4.dp),
		contentPadding = PaddingValues(bottom = 16.dp),
	) {
		item { TvSectionLabel(stringResource(R.string.properties), Modifier.padding(top = 0.dp)) }
		items(properties) { (key, value) ->
			// Focusable (no action) so the D-pad can scroll through the list.
			ListItem(
				selected = false,
				onClick = {},
				overlineContent = { Text(key) },
				headlineContent = { Text(value) },
			)
		}
		item { TvSectionLabel(stringResource(R.string.more_info)) }
		items(sections.size) { index ->
			ListItem(
				selected = false,
				onClick = { onSectionClick(sections[index]) },
				headlineContent = { Text(sectionTitles[index]) },
				trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null) },
			)
		}
	}
}
