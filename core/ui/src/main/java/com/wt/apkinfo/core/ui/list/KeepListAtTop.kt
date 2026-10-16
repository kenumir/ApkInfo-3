package com.wt.apkinfo.core.ui.list

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * When the list is scrolled to the very top, keeps it there after [items] change.
 *
 * By default LazyColumn preserves the first visible item by its key, so an item inserted above it
 * (e.g. an app that was just updated, with sorting by date) lands off screen and the list looks
 * as if it did not refresh. v2 solved the same with `onItemRangeInserted(0) -> scrollToPosition(0)`.
 * Lists scrolled further down keep their position.
 */
@Composable
fun KeepListAtTop(state: LazyListState, items: Any) {
	remember(items) {
		if (state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0) {
			// Applied before the next measure, so the key-based position is never shown.
			state.requestScrollToItem(0)
		}
		items
	}
}
