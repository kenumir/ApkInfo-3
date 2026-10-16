package com.wt.apkinfo.core.domain.policy

import java.util.Locale

/** Decides whether the application list may be presented to the user. */
fun interface ContentPolicy {
	fun isListingAllowed(): Boolean
}

/** Same rule as in v2: no listing for Russian and Belarusian locales. */
class LocaleContentPolicy(private val locale: () -> Locale = { Locale.getDefault() }) : ContentPolicy {

	override fun isListingAllowed(): Boolean = locale().language !in BLOCKED_LANGUAGES

	private companion object {
		val BLOCKED_LANGUAGES = setOf("ru", "be")
	}
}
