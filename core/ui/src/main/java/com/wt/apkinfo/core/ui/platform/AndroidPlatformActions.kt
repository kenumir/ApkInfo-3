package com.wt.apkinfo.core.ui.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.wt.apkinfo.core.domain.model.Market
import com.wt.apkinfo.core.domain.platform.AppLauncher
import com.wt.apkinfo.core.domain.platform.Clipboard
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.domain.platform.FileSharer
import com.wt.apkinfo.core.domain.platform.UrlOpener
import com.wt.apkinfo.core.ui.R
import java.io.File

internal class AndroidAppLauncher(
	private val starter: ActivityStarter,
	private val market: Market,
	private val crashReporter: CrashReporter,
) : AppLauncher {

	private val pm = starter.context.packageManager

	override fun launch(packageName: String, preferLeanback: Boolean) {
		// Both calls can throw an NPE for packages with a malformed launcher entry.
		val leanback = { runCatching { pm.getLeanbackLaunchIntentForPackage(packageName) }.getOrNull() }
		val launcher = { runCatching { pm.getLaunchIntentForPackage(packageName) }.getOrNull() }
		val intent = (if (preferLeanback) leanback() ?: launcher() else launcher() ?: leanback()) ?: return
		starter.start(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), report = true)
	}

	override fun uninstall(packageName: String) {
		starter.start(Intent(Intent.ACTION_DELETE, "package:$packageName".toUri()))
	}

	override fun openSystemDetails(packageName: String) {
		val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
		if (!starter.tryStart(details)) {
			starter.start(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS), report = true)
		}
	}

	override fun openInStore(packageName: String) {
		val marketIntent = Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()).apply {
			if (market == Market.GOOGLE) setPackage(PLAY_STORE_PACKAGE)
		}
		if (!starter.tryStart(marketIntent)) {
			val web = Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$packageName".toUri())
			if (!starter.tryStart(web)) crashReporter.logException(IllegalStateException("No market app and web browser"))
		}
	}

	private companion object {
		const val PLAY_STORE_PACKAGE = "com.android.vending"
	}
}

internal class AndroidUrlOpener(private val starter: ActivityStarter) : UrlOpener {
	override fun openUrl(url: String) {
		starter.tryStart(Intent(Intent.ACTION_VIEW, url.toUri()))
	}
}

internal class AndroidClipboard(
	private val context: Context,
	private val crashReporter: CrashReporter,
) : Clipboard {
	override fun copy(text: String) {
		try {
			context.getSystemService(ClipboardManager::class.java)
				.setPrimaryClip(ClipData.newPlainText("ApkInfo", text))
			// Android 13+ shows its own clipboard confirmation.
			if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
				Toast.makeText(context, R.string.toast_copied_to_clipboard, Toast.LENGTH_SHORT).show()
			}
		} catch (e: Exception) {
			crashReporter.logException(e)
		}
	}
}

/** Shares files through the `${applicationId}.fileprovider` FileProvider (declared by the app module). */
internal class AndroidFileSharer(
	private val starter: ActivityStarter,
	private val crashReporter: CrashReporter,
) : FileSharer {
	override fun share(file: File, mimeType: String) {
		val context = starter.context
		try {
			val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
			val send = Intent(Intent.ACTION_SEND).apply {
				type = mimeType
				putExtra(Intent.EXTRA_STREAM, uri)
				addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
			}
			starter.start(Intent.createChooser(send, context.getString(R.string.common_share)))
		} catch (e: Exception) {
			crashReporter.logException(e)
			starter.showError(e)
		}
	}
}
