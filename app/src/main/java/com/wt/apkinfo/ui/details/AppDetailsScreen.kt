package com.wt.apkinfo.ui.details

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.details.AppDetailsUi
import com.wt.apkinfo.core.ui.details.AppDetailsUiState
import com.wt.apkinfo.core.ui.details.AppDetailsViewModel
import com.wt.apkinfo.core.ui.details.DetailRowUi
import com.wt.apkinfo.core.ui.details.DetailSectionUi
import com.wt.apkinfo.core.ui.details.PropertyUi
import com.wt.apkinfo.core.ui.icons.AppIcon
import com.wt.apkinfo.core.ui.platform.LocalAppLauncher
import com.wt.apkinfo.core.ui.platform.LocalClipboard
import com.wt.apkinfo.core.ui.text.UiText
import com.wt.apkinfo.core.ui.text.asString
import com.wt.apkinfo.ui.theme.ApkInfoTheme
import com.wt.apkinfo.ui.theme.LocalExtraColors

/**
 * @param onShowApkFiles opens the APK files screen; `null` when sharing APKs is not available.
 */
@Composable
fun AppDetailsScreen(
	viewModel: AppDetailsViewModel,
	onBack: () -> Unit,
	onShowApkFiles: (() -> Unit)?,
) {
	val state by viewModel.uiState.collectAsStateWithLifecycle()
	if (state == AppDetailsUiState.NotFound) {
		LaunchedEffect(Unit) { onBack() }
	}
	val launcher = LocalAppLauncher.current
	val clipboard = LocalClipboard.current
	AppDetailsContent(
		details = (state as? AppDetailsUiState.Success)?.details,
		onBack = onBack,
		onLaunch = { launcher.launch(it, preferLeanback = false) },
		onUninstall = launcher::uninstall,
		onSystemDetails = launcher::openSystemDetails,
		onFindInStore = launcher::openInStore,
		onCopy = clipboard::copy,
		onShowApkFiles = onShowApkFiles,
	)
}

/** Stateless details screen; [details] `null` shows the loader. Package-name callbacks get the shown app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailsContent(
	details: AppDetailsUi?,
	onBack: () -> Unit,
	onLaunch: (String) -> Unit,
	onUninstall: (String) -> Unit,
	onSystemDetails: (String) -> Unit,
	onFindInStore: (String) -> Unit,
	onCopy: (String) -> Unit,
	onShowApkFiles: (() -> Unit)?,
) {
	var openSectionId by rememberSaveable { mutableStateOf<String?>(null) }

	Scaffold(
		containerColor = MaterialTheme.colorScheme.background,
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.details_title)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(painterResource(R.drawable.ic_arrow_back_white_24dp), stringResource(R.string.common_back))
					}
				},
				actions = {
					if (details != null) {
						DetailsMenu(
							onFindInMarket = { onFindInStore(details.packageName) },
							onCopy = { onCopy(details.clipboardText) },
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
			// Edge-to-edge: no bottom padding outside the scroll - the content scrolls under the
			// navigation bar and the bottom inset is added as the last item instead.
			val layoutDirection = LocalLayoutDirection.current
			Column(
				Modifier
					.padding(
						start = padding.calculateStartPadding(layoutDirection),
						top = padding.calculateTopPadding(),
						end = padding.calculateEndPadding(layoutDirection),
					)
					.fillMaxSize()
					.verticalScroll(rememberScrollState())
			) {
				Header(details)
				ActionsCard(
					canLaunch = details.canLaunch,
					onLaunch = { onLaunch(details.packageName) },
					onUninstall = { onUninstall(details.packageName) },
					onInfo = { onSystemDetails(details.packageName) },
				)
				ListHeader(stringResource(R.string.details_properties_header))
				details.properties.forEach { Property(it, onCopy) }
				ListHeader(stringResource(R.string.details_more_info_header))
				details.sections.forEach { section ->
					SectionRow(title = section.title.asString(), onClick = { openSectionId = section.id })
				}
				Spacer(Modifier.height(24.dp))
				Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
			}
		}
	}

	details?.sections?.firstOrNull { it.id == openSectionId }?.let { section ->
		DetailRowsDialog(section = section, onCopy = onCopy, onDismiss = { openSectionId = null })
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
				text = { Text(stringResource(R.string.details_action_find_in_store)) },
				onClick = {
					expanded = false
					onFindInMarket()
				},
			)
			DropdownMenuItem(
				text = { Text(stringResource(R.string.common_copy)) },
				onClick = {
					expanded = false
					onCopy()
				},
			)
			if (onShare != null) {
				DropdownMenuItem(
					text = { Text(stringResource(R.string.common_share)) },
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
private fun Header(details: AppDetailsUi) {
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
				version = details.iconVersion,
				modifier = Modifier.align(Alignment.Center),
			)
			details.badge?.let { badge ->
				Text(
					text = badge.asString().uppercase(),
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
private fun CenteredText(text: String, size: TextUnit, color: Color, top: Int) {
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
				MainAction(R.drawable.ic_launch_action, stringResource(R.string.details_action_launch), onLaunch)
				ActionDivider()
			}
			MainAction(R.drawable.outline_delete, stringResource(R.string.details_action_uninstall), onUninstall)
			ActionDivider()
			MainAction(R.drawable.ic_info_outline_action, stringResource(R.string.details_action_app_info), onInfo)
		}
	}
}

@Composable
private fun RowScope.MainAction(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
	Column(
		modifier = Modifier
			.weight(1f)
			.fillMaxHeight()
			.clickable(onClick = onClick)
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		// All actions share the height of the tallest one (e.g. a label wrapped to two lines),
		// the content of the others is centered within it.
		verticalArrangement = Arrangement.Center,
	) {
		Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
		Spacer(Modifier.height(8.dp))
		Text(
			text = label,
			textAlign = TextAlign.Center,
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
private fun Property(property: PropertyUi, onCopy: (String) -> Unit) {
	val value = property.value.asString()
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 56.dp)
			.clickable { onCopy(value) }
			.padding(horizontal = 16.dp),
	) {
		Text(
			text = property.label.asString(),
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

@Preview(showBackground = true)
@Composable
private fun AppDetailsContentPreview() {
	ApkInfoTheme(darkTheme = false) {
		AppDetailsContent(
			details = AppDetailsUi(
				packageName = "com.android.chrome",
				name = "Chrome",
				versionName = "141.0.7390.122",
				iconVersion = 0,
				badge = UiText.Plain("System"),
				canLaunch = true,
				properties = listOf(PropertyUi(UiText.Plain("Version code"), UiText.Plain("739012233"))),
				sections = listOf(
					DetailSectionUi("permissions", UiText.Plain("Permissions (1)"), listOf(DetailRowUi(UiText.Plain("android.permission.INTERNET")))),
				),
				clipboardText = "",
			),
			onBack = {},
			onLaunch = {},
			onUninstall = {},
			onSystemDetails = {},
			onFindInStore = {},
			onCopy = {},
			onShowApkFiles = null,
		)
	}
}
