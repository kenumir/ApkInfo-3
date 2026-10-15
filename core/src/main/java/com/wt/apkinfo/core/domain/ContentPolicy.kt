package com.wt.apkinfo.core.domain

import java.util.Locale

/** Decides whether the application list may be presented to the user. */
fun interface ContentPolicy {
	fun isListingAllowed(locale: Locale): Boolean
}

/** Same rule as in v2: no listing for Russian and Belarusian locales. */
class LocaleContentPolicy : ContentPolicy {
	override fun isListingAllowed(locale: Locale): Boolean =
		locale.language !in BLOCKED_LANGUAGES

	private companion object {
		val BLOCKED_LANGUAGES = setOf("ru", "be")
	}
}
