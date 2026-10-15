package com.wt.apkinfo.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocaleContentPolicyTest {

	private val policy = LocaleContentPolicy()

	@Test
	fun `blocks russian and belarusian`() {
		assertFalse(policy.isListingAllowed(Locale.forLanguageTag("ru-RU")))
		assertFalse(policy.isListingAllowed(Locale.forLanguageTag("be-BY")))
	}

	@Test
	fun `allows other languages`() {
		assertTrue(policy.isListingAllowed(Locale.forLanguageTag("uk-UA")))
		assertTrue(policy.isListingAllowed(Locale.forLanguageTag("pl-PL")))
		assertTrue(policy.isListingAllowed(Locale.ENGLISH))
	}
}
