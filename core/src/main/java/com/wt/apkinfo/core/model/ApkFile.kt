package com.wt.apkinfo.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class ApkFile(
	val name: String,
	val path: String,
	val size: Long,
)
