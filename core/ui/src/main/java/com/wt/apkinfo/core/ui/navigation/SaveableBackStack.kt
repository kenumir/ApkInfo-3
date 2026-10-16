package com.wt.apkinfo.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList

/**
 * Navigation back stack that survives configuration changes and process death.
 * Each app defines its own destinations and how they are encoded.
 */
@Composable
fun <T : Any> rememberSaveableBackStack(
	start: T,
	encode: (T) -> String,
	decode: (String) -> T,
): SnapshotStateList<T> {
	val saver = remember {
		listSaver<SnapshotStateList<T>, String>(
			save = { stack -> stack.map(encode) },
			restore = { saved -> saved.map(decode).toMutableStateList() },
		)
	}
	return rememberSaveable(saver = saver) { mutableStateListOf(start) }
}

/** Removes the top destination, never the start one. */
fun <T> SnapshotStateList<T>.pop() {
	if (size > 1) removeAt(lastIndex)
}
