package com.wt.apkinfo.core.domain

interface CrashReporter {
	fun setUser(id: String)
	fun log(message: String)
	fun logException(throwable: Throwable)
}
