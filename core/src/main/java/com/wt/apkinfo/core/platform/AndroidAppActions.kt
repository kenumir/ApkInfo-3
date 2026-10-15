package com.wt.apkinfo.core.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.wt.apkinfo.core.R
import com.wt.apkinfo.core.domain.AppActions
import com.wt.apkinfo.core.domain.CrashReporter
import com.wt.apkinfo.core.model.Market
import java.io.File

/** [AppActions] implemented with Android intents. Needs an Activity context. */
class AndroidAppActions(
	private val context: Context,
	private val market: Market,
	private val crashReporter: CrashReporter,
) : AppActions {

	override fun launch(packageName: String, preferLeanback: Boolean) {
		val pm = context.packageManager
		val intent = if (preferLeanback) {
			pm.getLeanbackLaunchIntentForPackage(packageName) ?: pm.getLaunchIntentForPackage(packageName)
		} else {
			pm.getLaunchIntentForPackage(packageName) ?: pm.getLeanbackLaunchIntentForPackage(packageName)
		} ?: return
		start(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), report = true)
	}

	override fun uninstall(packageName: String) {
		start(Intent(Intent.ACTION_DELETE, "package:$packageName".toUri()))
	}

	override fun openSystemDetails(packageName: String) {
		val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
		if (!tryStart(details)) {
			start(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS), report = true)
		}
	}

	override fun openInStore(packageName: String) {
		val marketIntent = Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()).apply {
			if (market == Market.GOOGLE) setPackage(PLAY_STORE_PACKAGE)
		}
		if (!tryStart(marketIntent)) {
			val web = Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$packageName".toUri())
			if (!tryStart(web)) crashReporter.logException(IllegalStateException("No market app and web browser"))
		}
	}

	override fun openUrl(url: String) {
		tryStart(Intent(Intent.ACTION_VIEW, url.toUri()))
	}

	override fun copyToClipboard(text: String) {
		try {
			context.getSystemService(ClipboardManager::class.java)
				.setPrimaryClip(ClipData.newPlainText("ApkInfo", text))
			// Android 13+ shows its own clipboard confirmation.
			if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
				Toast.makeText(context, R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
			}
		} catch (e: Exception) {
			crashReporter.logException(e)
		}
	}

	override fun shareFile(file: File, mimeType: String) {
		try {
			val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
			val send = Intent(Intent.ACTION_SEND).apply {
				type = mimeType
				putExtra(Intent.EXTRA_STREAM, uri)
				addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
			}
			start(Intent.createChooser(send, context.getString(R.string.share)))
		} catch (e: Exception) {
			crashReporter.logException(e)
			showError(e)
		}
	}

	private fun tryStart(intent: Intent): Boolean = try {
		context.startActivity(intent)
		true
	} catch (_: ActivityNotFoundException) {
		false
	} catch (_: SecurityException) {
		false
	}

	private fun start(intent: Intent, report: Boolean = false) {
		try {
			context.startActivity(intent)
		} catch (e: Exception) {
			if (report) crashReporter.logException(e)
			showError(e)
		}
	}

	private fun showError(e: Exception) {
		Toast.makeText(context, context.getString(R.string.app_run_error, e.message), Toast.LENGTH_LONG).show()
	}

	private companion object {
		const val PLAY_STORE_PACKAGE = "com.android.vending"
	}
}
