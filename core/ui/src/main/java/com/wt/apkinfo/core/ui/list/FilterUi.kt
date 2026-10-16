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
	val chipLabel: UiText get() = UiText.res(R.string.filter_placeholder, title, selected.label)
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
			FilterKind.SORT -> R.string.sort
			FilterKind.TYPE -> R.string.type
			FilterKind.INSTALLER -> R.string.installer
			FilterKind.TARGET_SDK -> R.string.filter_target_sdk
		}
	)

private val FilterChoice.label: UiText
	get() = when (this) {
		is FilterChoice.Sort -> UiText.res(
			when (order) {
				SortOrder.NAME -> R.string.sort_name
				SortOrder.DATE -> R.string.sort_date
				SortOrder.PACKAGE -> R.string.sort_package
			}
		)
		is FilterChoice.Type -> UiText.res(
			when (type) {
				AppTypeFilter.ALL -> R.string.type_all
				AppTypeFilter.USER -> R.string.type_user
				AppTypeFilter.DEBUG -> R.string.type_debug
				AppTypeFilter.SYSTEM -> R.string.type_system
			}
		)
		is FilterChoice.Installer -> UiText.res(
			when (installer) {
				InstallerFilter.ALL -> R.string.installer_all
				InstallerFilter.PLAY_STORE -> R.string.installer_vending
				InstallerFilter.APP_GALLERY -> R.string.installer_huawei
				InstallerFilter.EMPTY -> R.string.installer_empty
			}
		)
		is FilterChoice.TargetSdk -> sdk?.let { UiText.Plain(it.toString()) } ?: UiText.res(R.string.filter_target_sdk_all)
	}
