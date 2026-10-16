package com.wt.apkinfo.core.ui.list

import androidx.compose.runtime.Immutable
import com.wt.apkinfo.core.domain.filter.FilterChoice
import com.wt.apkinfo.core.domain.filter.FilterKind
import com.wt.apkinfo.core.domain.model.AppFilters
import com.wt.apkinfo.core.domain.model.AppTypeFilter
import com.wt.apkinfo.core.domain.model.InstallerFilter
import com.wt.apkinfo.core.domain.model.SortOrder
import com.wt.apkinfo.core.ui.R
import com.wt.apkinfo.core.ui.text.UiText

/** One filter of the list (chip / side panel item) with its options. */
@Immutable
data class FilterUi(
	val kind: FilterKind,
	val title: UiText,
	val options: List<FilterOptionUi>,
) {
	val selected: FilterOptionUi get() = options.firstOrNull { it.selected } ?: options.first()

	/** E.g. "Sort: Name". */
	val chipLabel: UiText get() = UiText.res(R.string.filter_chip_label, title, selected.label)
}

@Immutable
data class FilterOptionUi(
	val choice: FilterChoice,
	val label: UiText,
	val selected: Boolean,
)

internal fun AppFilters.toFilterUi(): List<FilterUi> = FilterKind.entries.map { kind ->
	FilterUi(
		kind = kind,
		title = kind.title,
		options = kind.choices.map { FilterOptionUi(it, it.label, it.isSelectedIn(this)) },
	)
}

private val FilterKind.title: UiText
	get() = UiText.res(
		when (this) {
			FilterKind.SORT -> R.string.filter_sort
			FilterKind.TYPE -> R.string.filter_type
			FilterKind.INSTALLER -> R.string.filter_installer
			FilterKind.TARGET_SDK -> R.string.filter_target_sdk
		}
	)

private val FilterChoice.label: UiText
	get() = when (this) {
		is FilterChoice.Sort -> UiText.res(
			when (order) {
				SortOrder.NAME -> R.string.filter_sort_name
				SortOrder.DATE -> R.string.filter_sort_date
				SortOrder.PACKAGE -> R.string.filter_sort_package
			}
		)
		is FilterChoice.Type -> UiText.res(
			when (type) {
				AppTypeFilter.ALL -> R.string.filter_type_all
				AppTypeFilter.USER -> R.string.filter_type_user
				AppTypeFilter.DEBUG -> R.string.filter_type_debug
				AppTypeFilter.SYSTEM -> R.string.filter_type_system
			}
		)
		is FilterChoice.Installer -> UiText.res(
			when (installer) {
				InstallerFilter.ALL -> R.string.filter_installer_all
				InstallerFilter.PLAY_STORE -> R.string.filter_installer_play_store
				InstallerFilter.APP_GALLERY -> R.string.filter_installer_app_gallery
				InstallerFilter.EMPTY -> R.string.filter_installer_none
			}
		)
		is FilterChoice.TargetSdk -> sdk?.let { UiText.Plain(it.toString()) } ?: UiText.res(R.string.filter_target_sdk_all)
	}
