package com.wt.apkinfo.ui.details

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.wt.apkinfo.ui.theme.LocalExtraColors

/**
 * @param onShowApkFiles opens the APK files screen; `null` when sharing APKs is not available.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailsScreen(
	packageName: String,
	onBack: () -> Unit,
	onShowApkFiles: (() -> Unit)?,
) {
	val container = LocalAppContainer.current
	val viewModel: AppDetailsViewModel = viewModel(factory = container.appDetailsViewModelFactory(packageName))
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	val actions = LocalAppActions.current
	var openSection by rememberSaveable { mutableStateOf<DetailSection?>(null) }

	if (state == AppDetailsUiState.NotFound) {
		LaunchedEffect(Unit) { onBack() }
	}
	val details = (state as? AppDetailsUiState.Success)?.details

	Scaffold(
		containerColor = MaterialTheme.colorScheme.background,
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.app_details)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(painterResource(R.drawable.ic_arrow_back_white_24dp), stringResource(R.string.back))
					}
				},
				actions = {
					if (details != null) {
						DetailsMenu(
							onFindInMarket = { actions.openInStore(packageName) },
							onCopy = { actions.copyToClipboard(details.toClipboardText()) },
							onShare = onShowApkFiles,
						)
					}
				},
				colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
			)
		},
	) { padding ->
		if (details == null) {
			Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
				CircularProgressIndicator()
			}
		} else {
			DetailsContent(
				details = details,
				onSectionClick = { openSection = it },
				modifier = Modifier.padding(padding),
			)
		}
	}

	val section = openSection
	if (section != null && details != null) {
		val items = details.items(section)
		DetailItemsDialog(
			title = sectionTitle(section, items.size),
			items = items,
			onItemClick = { actions.copyToClipboard(it.toClipboardText()) },
			onDismiss = { openSection = null },
		)
	}
}

@Composable
private fun DetailsMenu(onFindInMarket: () -> Unit, onCopy: () -> Unit, onShare: (() -> Unit)?) {
	var expanded by rememberSaveable { mutableStateOf(false) }
	Box {
		IconButton(onClick = { expanded = true }) {
			Icon(painterResource(R.drawable.ic_more_vert), contentDescription = null)
		}
		DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
			DropdownMenuItem(
				text = { Text(stringResource(R.string.find_in_market)) },
				onClick = {
					expanded = false
					onFindInMarket()
				},
			)
			DropdownMenuItem(
				text = { Text(stringResource(R.string.copy)) },
				onClick = {
					expanded = false
					onCopy()
				},
			)
			if (onShare != null) {
				DropdownMenuItem(
					text = { Text(stringResource(R.string.share)) },
					onClick = {
						expanded = false
						onShare()
					},
				)
			}
		}
	}
}

@Composable
private fun DetailsContent(
	details: AppDetails,
	onSectionClick: (DetailSection) -> Unit,
	modifier: Modifier = Modifier,
) {
	val actions = LocalAppActions.current
	Column(
		modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
	) {
		Header(details)
		ActionsCard(
			canLaunch = details.hasLauncher || details.hasLeanbackLauncher,
			onLaunch = { actions.launch(details.packageName, preferLeanback = false) },
			onUninstall = { actions.uninstall(details.packageName) },
			onInfo = { actions.openSystemDetails(details.packageName) },
		)

		ListHeader(stringResource(R.string.properties))
		Property(stringResource(R.string.version_code), details.versionCode.toString())
		Property(stringResource(R.string.sdk), stringResource(R.string.details_sdk, details.minSdk, details.targetSdk))
		Property(
			stringResource(R.string.time),
			stringResource(
				R.string.details_time,
				Formatters.fullDate(details.firstInstallTime),
				Formatters.fullDate(details.lastUpdateTime),
			),
		)
		Property(stringResource(R.string.installer_package), details.installerPackage ?: stringResource(R.string.not_set))

		ListHeader(stringResource(R.string.more_info))
		DetailSection.entries.forEach { section ->
			val count = details.items(section).size
			if (count > 0) {
				SectionRow(title = sectionTitle(section, count), onClick = { onSectionClick(section) })
			}
		}
		Spacer(Modifier.height(24.dp))
		Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
	}
}

@Composable
private fun sectionTitle(section: DetailSection, count: Int): String =
	if (section == DetailSection.OTHER_PROPERTIES) stringResource(section.titleRes)
	else stringResource(section.titleRes, count)

@Composable
private fun Header(details: AppDetails) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Box(Modifier.size(88.dp)) {
			AppIcon(
				packageName = details.packageName,
				size = 80.dp,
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
					fontSize = 8.sp,
					color = Color.White,
					modifier = Modifier
						.align(Alignment.BottomEnd)
						.background(LocalExtraColors.current.badge, RoundedCornerShape(5.dp))
						.padding(horizontal = 4.dp, vertical = 1.dp),
				)
			}
		}
		CenteredText(details.name, 16.sp, MaterialTheme.colorScheme.onSurface, top = 16)
		CenteredText(details.packageName, 14.sp, MaterialTheme.colorScheme.onSurfaceVariant, top = 2)
		details.versionName?.let {
			CenteredText(it, 12.sp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f), top = 2)
		}
	}
}

@Composable
private fun CenteredText(text: String, size: androidx.compose.ui.unit.TextUnit, color: Color, top: Int) {
	Text(
		text = text,
		fontSize = size,
		color = color,
		maxLines = 2,
		overflow = TextOverflow.Ellipsis,
		textAlign = TextAlign.Center,
		modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = top.dp),
	)
}

@Composable
private fun ActionsCard(canLaunch: Boolean, onLaunch: () -> Unit, onUninstall: () -> Unit, onInfo: () -> Unit) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.surfaceContainerLow,
		modifier = Modifier
			.padding(start = 16.dp, end = 16.dp, top = 16.dp)
			.fillMaxWidth(),
	) {
		Row(Modifier.height(IntrinsicSize.Min)) {
			if (canLaunch) {
				MainAction(R.drawable.ic_launch_action, stringResource(R.string.launch), onLaunch)
				ActionDivider()
			}
			MainAction(R.drawable.outline_delete, stringResource(R.string.action_uninstall), onUninstall)
			ActionDivider()
			MainAction(R.drawable.ic_info_outline_action, stringResource(R.string.more_info), onInfo)
		}
	}
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MainAction(
	@DrawableRes icon: Int,
	label: String,
	onClick: () -> Unit,
) {
	Column(
		modifier = Modifier
			.weight(1f)
			.fillMaxHeight()
			.clickable(onClick = onClick)
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
		Spacer(Modifier.height(8.dp))
		Text(
			text = label,
			textAlign = TextAlign.Center,
			minLines = 2,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
			color = MaterialTheme.colorScheme.onSurface,
		)
	}
}

@Composable
private fun ActionDivider() {
	Box(
		Modifier
			.width(1.dp)
			.fillMaxHeight()
			.background(MaterialTheme.colorScheme.surface)
	)
}

@Composable
private fun ListHeader(text: String) {
	Text(
		text = text.uppercase(),
		fontSize = 14.sp,
		color = MaterialTheme.colorScheme.tertiary,
		modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
	)
}

@Composable
private fun Property(key: String, value: String) {
	val actions = LocalAppActions.current
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable { actions.copyToClipboard(value) }
			.padding(horizontal = 16.dp),
	) {
		Text(
			text = key,
			fontSize = 14.sp,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.padding(top = 16.dp),
		)
		Text(
			text = value,
			fontSize = 16.sp,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(top = 2.dp, bottom = 16.dp),
		)
	}
}

@Composable
private fun SectionRow(title: String, onClick: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable(onClick = onClick)
			.padding(horizontal = 16.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Text(
			text = title,
			fontSize = 16.sp,
			fontWeight = FontWeight.Bold,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.weight(1f),
		)
		Icon(
			painter = painterResource(R.drawable.ic_chevron_right),
			contentDescription = null,
			tint = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}
