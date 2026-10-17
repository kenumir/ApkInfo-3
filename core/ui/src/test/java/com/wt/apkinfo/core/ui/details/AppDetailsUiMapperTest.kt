package com.wt.apkinfo.core.ui.details

import com.wt.apkinfo.core.domain.model.ComponentEntry
import com.wt.apkinfo.core.domain.model.MetadataEntry
import com.wt.apkinfo.core.domain.model.PermissionEntry
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.appDetails
import com.wt.apkinfo.core.ui.text.UiText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDetailsUiMapperTest {

	private val mapper = AppDetailsUiMapper { "date-$it" }

	@Test
	fun `maps header, badge and launch flag`() {
		val ui = mapper.map(appDetails())
		assertEquals("Example", ui.name)
		assertEquals("1.2.3", ui.versionName)
		assertEquals(UiText.res(R.string.details_badge_system), ui.badge)
		assertTrue(ui.canLaunch)
		assertEquals(2L, ui.iconVersion)
	}

	@Test
	fun `debuggable badge wins over system`() {
		assertEquals(UiText.res(R.string.details_badge_debug), mapper.map(appDetails().copy(isDebuggable = true)).badge)
		assertNull(mapper.map(appDetails().copy(isSystem = false)).badge)
	}

	@Test
	fun `properties are formatted with fallbacks`() {
		val properties = mapper.map(appDetails()).properties
		assertEquals(UiText.Plain("123"), properties[0].value)
		assertEquals(UiText.res(R.string.details_time_value, "date-1", "date-2"), properties[3].value)
		assertEquals(UiText.res(R.string.details_installer_not_set), properties[4].value)
	}

	@Test
	fun `signature is listed after sdk only when known`() {
		val signature = mapper.map(appDetails()).properties[2]
		assertEquals(UiText.res(R.string.details_signature), signature.label)
		assertEquals(UiText.Plain("aa:bb"), signature.value)

		val labels = mapper.map(appDetails().copy(signature = null)).properties.map { it.label }
		assertTrue(UiText.res(R.string.details_signature) !in labels)
	}

	@Test
	fun `only non empty sections are listed, other properties always last`() {
		val details = appDetails().copy(
			metadata = listOf(MetadataEntry("key", "value")),
			permissions = listOf(PermissionEntry("android.permission.INTERNET"), PermissionEntry("x.CUSTOM", "Custom")),
			providers = listOf(ComponentEntry("x.Provider", "Provider", "x.authority")),
		)
		val sections = mapper.map(details).sections

		assertEquals(
			listOf(AppDetailsUiMapper.METADATA, AppDetailsUiMapper.PERMISSIONS, AppDetailsUiMapper.PROVIDERS, AppDetailsUiMapper.OTHER_PROPERTIES),
			sections.map { it.id },
		)
		assertEquals(UiText.res(R.string.details_section_permissions, 2), sections[1].title)
		assertEquals(DetailRowUi(UiText.Plain("x.CUSTOM"), UiText.Plain("Custom")), sections[1].rows[1])
		assertEquals(
			DetailRowUi(UiText.Plain("Provider"), UiText.Plain("x.Provider"), UiText.Plain("x.authority")),
			sections[2].rows.single(),
		)
		assertEquals(3, sections.last().rows.size)
	}

	@Test
	fun `clipboard text keeps the v2 format`() {
		assertEquals(
			"Name: Example\nPackage: com.example\nSignature: aa:bb\nVersion name: 1.2.3\nVersion Code: 123",
			mapper.map(appDetails()).clipboardText,
		)
	}
}
