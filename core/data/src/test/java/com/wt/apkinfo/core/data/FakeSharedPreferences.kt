package com.wt.apkinfo.core.data

import android.content.SharedPreferences

/** In-memory SharedPreferences for JVM tests (edits apply immediately). */
class FakeSharedPreferences(initial: Map<String, Any?> = emptyMap()) : SharedPreferences {

	val values: MutableMap<String, Any?> = initial.toMutableMap()

	override fun getAll(): Map<String, *> = values
	override fun getString(key: String, defValue: String?) = values[key] as? String ?: defValue
	override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? {
		@Suppress("UNCHECKED_CAST")
		return values[key] as? Set<String> ?: defValues
	}
	override fun getInt(key: String, defValue: Int) = values[key] as? Int ?: defValue
	override fun getLong(key: String, defValue: Long) = values[key] as? Long ?: defValue
	override fun getFloat(key: String, defValue: Float) = values[key] as? Float ?: defValue
	override fun getBoolean(key: String, defValue: Boolean) = values[key] as? Boolean ?: defValue
	override fun contains(key: String) = key in values
	override fun edit(): SharedPreferences.Editor = Editor()
	override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) = Unit
	override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

	private inner class Editor : SharedPreferences.Editor {
		override fun putString(key: String, value: String?) = apply { values[key] = value }
		override fun putStringSet(key: String, value: Set<String>?) = apply { values[key] = value }
		override fun putInt(key: String, value: Int) = apply { values[key] = value }
		override fun putLong(key: String, value: Long) = apply { values[key] = value }
		override fun putFloat(key: String, value: Float) = apply { values[key] = value }
		override fun putBoolean(key: String, value: Boolean) = apply { values[key] = value }
		override fun remove(key: String) = apply { values.remove(key) }
		override fun clear() = apply { values.clear() }
		override fun commit() = true
		override fun apply() = Unit
	}
}
