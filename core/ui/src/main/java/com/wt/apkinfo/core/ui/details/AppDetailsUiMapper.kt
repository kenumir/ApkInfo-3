package com.wt.apkinfo.core.ui.details

import androidx.annotation.StringRes
import com.wt.apkinfo.core.domain.model.AppDetails
import com.wt.apkinfo.core.domain.model.ComponentEntry
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.format.Formatters
import com.wt.apkinfo.core.ui.text.UiText

/** Maps domain [AppDetails] to the presentation model of the details screen. */
class AppDetailsUiMapper(private val formatDate: (Long) -> String = Formatters::fullDate) {

	fun map(details: AppDetails): AppDetailsUi = with(details) {
		AppDetailsUi(
			packageName = packageName,
			name = name,
			versionName = versionName,
			iconVersion = lastUpdateTime,
			badge = when {
				isDebuggable -> UiText.res(R.string.details_badge_debug)
				isSystem -> UiText.res(R.string.details_badge_system)
				else -> null
			},
			canLaunch = canLaunch,
			properties = properties(),
			sections = sections(),
			clipboardText = "Name: $name\nPackage: $packageName\nSignature: $signature\n" +
				"Version name: $versionName\nVersion Code: $versionCode",
		)
	}

	private fun AppDetails.properties() = listOfNotNull(
		PropertyUi(UiText.res(R.string.details_version_code), UiText.Plain(versionCode.toString())),
		PropertyUi(UiText.res(R.string.details_sdk), UiText.res(R.string.details_sdk_value, minSdk, targetSdk)),
		signature?.let { PropertyUi(UiText.res(R.string.details_signature), UiText.Plain(it)) },
		PropertyUi(
			UiText.res(R.string.details_time),
			UiText.res(R.string.details_time_value, formatDate(firstInstallTime), formatDate(lastUpdateTime)),
		),
		PropertyUi(
			UiText.res(R.string.details_installer),
			installerPackage?.let { UiText.Plain(it) } ?: UiText.res(R.string.details_installer_not_set),
		),
	)

	private fun AppDetails.sections(): List<DetailSectionUi> = buildList {
		addSection(METADATA, R.string.details_section_metadata, metadata.map { DetailRowUi(plain(it.value), plain(it.key)) })
		addSection(PERMISSIONS, R.string.details_section_permissions, permissions.map { DetailRowUi(plain(it.name), it.label?.let(::plain)) })
		addSection(ACTIVITIES, R.string.details_section_activities, activities.map(::componentRow))
		addSection(SERVICES, R.string.details_section_services, services.map(::componentRow))
		addSection(PROVIDERS, R.string.details_section_providers, providers.map(::componentRow))
		addSection(RECEIVERS, R.string.details_section_receivers, receivers.map(::componentRow))
		add(
			DetailSectionUi(
				id = OTHER_PROPERTIES,
				title = UiText.res(R.string.details_section_other_properties),
				rows = listOf(
					flagRow(R.string.details_flag_large_heap, isLargeHeap),
					flagRow(R.string.details_flag_hardware_accelerated, isHardwareAccelerated),
					flagRow(R.string.details_flag_supports_rtl, isSupportsRtl),
				),
			)
		)
	}

	private fun MutableList<DetailSectionUi>.addSection(id: String, @StringRes title: Int, rows: List<DetailRowUi>) {
		if (rows.isNotEmpty()) add(DetailSectionUi(id, UiText.res(title, rows.size), rows))
	}

	private fun componentRow(entry: ComponentEntry) =
		DetailRowUi(value = plain(entry.label), caption = plain(entry.name), extra = entry.authority?.let(::plain))

	private fun flagRow(@StringRes caption: Int, value: Boolean) =
		DetailRowUi(value = plain(value.toString()), caption = UiText.res(caption))

	private fun plain(value: String): UiText = UiText.Plain(value)

	companion object {
		const val METADATA = "metadata"
		const val PERMISSIONS = "permissions"
		const val ACTIVITIES = "activities"
		const val SERVICES = "services"
		const val PROVIDERS = "providers"
		const val RECEIVERS = "receivers"
		const val OTHER_PROPERTIES = "other"
	}
}
