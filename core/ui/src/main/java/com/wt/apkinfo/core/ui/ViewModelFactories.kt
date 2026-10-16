package com.wt.apkinfo.core.ui

import androidx.lifecycle.ViewModelProvider

/** Creates ViewModels with their dependencies; implemented by the composition root. */
interface ViewModelFactories {
	fun appList(): ViewModelProvider.Factory
	fun appDetails(packageName: String): ViewModelProvider.Factory
	fun apkFiles(packageName: String): ViewModelProvider.Factory
	fun appSettings(): ViewModelProvider.Factory
}
