package com.wt.apkinfo.core.domain.filter

import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterKindTest {

	@Test
	fun `every choice selects itself after being applied`() {
		FilterKind.entries.forEach { kind ->
			kind.choices.forEach { choice ->
				val applied = choice.applyTo(AppFilters())
				assertTrue("$choice", choice.isSelectedIn(applied))
				assertEquals(choice, kind.selectedChoice(applied))
			}
		}
	}

	@Test
	fun `applying a choice changes only its own filter`() {
		val start = AppFilters(SortOrder.DATE, AppTypeFilter.USER, InstallerFilter.PLAY_STORE, 35)
		assertEquals(start.copy(type = AppTypeFilter.SYSTEM), FilterChoice.Type(AppTypeFilter.SYSTEM).applyTo(start))
		assertEquals(start.copy(targetSdk = null), FilterChoice.TargetSdk(null).applyTo(start))
	}

	@Test
	fun `default filters select the first option of every kind`() {
		FilterKind.entries.forEach { kind ->
			assertEquals(kind.choices.first(), kind.selectedChoice(AppFilters()))
		}
	}
}
