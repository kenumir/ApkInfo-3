package com.wt.apkinfo.core.ui.format

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object Formatters {

	// Cached per thread and per locale, so a language change at runtime switches digits too.
	private val fullDate = ThreadLocal<Pair<Locale, SimpleDateFormat>>()

	fun fullDate(timestamp: Long): String {
		if (timestamp <= 0L) return "-"
		val locale = Locale.getDefault()
		val format = fullDate.get()?.takeIf { it.first == locale }?.second
			?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", locale).also { fullDate.set(locale to it) }
		return format.format(Date(timestamp))
	}

	fun fileSize(size: Long): String {
		if (size <= 0) return "0"
		val units = arrayOf("B", "kB", "MB", "GB", "TB")
		val group = (log10(size.toDouble()) / log10(1024.0)).toInt().coerceAtMost(units.lastIndex)
		return DecimalFormat("#,##0.##").format(size / 1024.0.pow(group)) + " " + units[group]
	}
}
