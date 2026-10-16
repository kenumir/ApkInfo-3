package com.wt.apkinfo.core.ui.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.wt.apkinfo.core.domain.model.Market
import com.wt.apkinfo.core.domain.platform.AppLauncher
import com.wt.apkinfo.core.domain.platform.Clipboard
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.platform.FileSharer
import com.wt.apkinfo.core.domain.platform.UrlOpener

/**
 * Platform actions bound to an Activity. Only the composition root sees this bundle -
 * screens ask for the single capability they need through its own composition local.
 */
@Immutable
class PlatformActions(
	val appLauncher: AppLauncher,
	val urlOpener: UrlOpener,
	val clipboard: Clipboard,
	val fileSharer: FileSharer,
) {
	companion object {
		/** @param activityContext context able to start activities (an Activity). */
		fun create(activityContext: Context, market: Market, crashReporter: CrashReporter): PlatformActions {
			val starter = ActivityStarter(activityContext, crashReporter)
			return PlatformActions(
				appLauncher = AndroidAppLauncher(starter, market, crashReporter),
				urlOpener = AndroidUrlOpener(starter),
				clipboard = AndroidClipboard(activityContext, crashReporter),
				fileSharer = AndroidFileSharer(starter, crashReporter),
			)
		}
	}
}

val LocalAppLauncher = staticCompositionLocalOf<AppLauncher> { error("AppLauncher not provided") }
val LocalUrlOpener = staticCompositionLocalOf<UrlOpener> { error("UrlOpener not provided") }
val LocalClipboard = staticCompositionLocalOf<Clipboard> { error("Clipboard not provided") }
val LocalFileSharer = staticCompositionLocalOf<FileSharer> { error("FileSharer not provided") }

@Composable
fun ProvidePlatformActions(actions: PlatformActions, content: @Composable () -> Unit) {
	CompositionLocalProvider(
		LocalAppLauncher provides actions.appLauncher,
		LocalUrlOpener provides actions.urlOpener,
		LocalClipboard provides actions.clipboard,
		LocalFileSharer provides actions.fileSharer,
		content = content,
	)
}
