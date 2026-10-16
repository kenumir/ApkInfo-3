package com.wt.apkinfo.core.domain.policy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocaleContentPolicyTest {

	private fun policy(tag: String) = LocaleContentPolicy { Locale.forLanguageTag(tag) }

	@Test
	fun `blocks russian and belarusian`() {
		assertFalse(policy("ru-RU").isListingAllowed())
		assertFalse(policy("be-BY").isListingAllowed())
	}

	@Test
	fun `allows other languages`() {
		assertTrue(policy("uk-UA").isListingAllowed())
		assertTrue(policy("pl-PL").isListingAllowed())
		assertTrue(policy("en").isListingAllowed())
	}
}
