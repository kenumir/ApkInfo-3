package com.wt.apkinfo.core.ui.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.wt.apkinfo.core.domain.platform.CrashReporter
import com.wt.apkinfo.core.ui.R

/** Starts activities and reports failures in one consistent way. Needs an Activity context. */
internal class ActivityStarter(
	val context: Context,
	private val crashReporter: CrashReporter,
) {
	/** @return `false` when no activity can handle the intent. */
	fun tryStart(intent: Intent): Boolean = try {
		context.startActivity(intent)
		true
	} catch (_: ActivityNotFoundException) {
		false
	} catch (_: SecurityException) {
		false
	}

	/** Starts the intent; a failure is shown to the user (and optionally reported). */
	fun start(intent: Intent, report: Boolean = false) {
		try {
			context.startActivity(intent)
		} catch (e: Exception) {
			if (report) crashReporter.logException(e)
			showError(e)
		}
	}

	fun showError(e: Exception) {
		Toast.makeText(context, context.getString(R.string.error_start_failed, e.message), Toast.LENGTH_LONG).show()
	}
}
