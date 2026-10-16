package com.wt.apkinfo.core.data

import android.content.Context
import com.wt.apkinfo.core.domain.model.ApkFile
import com.wt.apkinfo.core.domain.repository.ApkFilesRepository
import com.wt.apkinfo.core.domain.repository.AppDetailsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class FileApkFilesRepository(
	context: Context,
	private val appDetailsRepository: AppDetailsRepository,
	private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ApkFilesRepository {

	private val appContext = context.applicationContext

	override suspend fun getApkFiles(packageName: String): List<ApkFile> = withContext(ioDispatcher) {
		val appInfo = runCatching { appContext.packageManager.applicationInfoCompat(packageName) }.getOrNull()
			?: return@withContext emptyList()
		val baseApk = File(appInfo.publicSourceDir)
		val splits = baseApk.parentFile
			?.listFiles { _, name -> name.endsWith(".apk") }
			?.sortedBy { it.name }
		(splits ?: listOf(baseApk)).map { ApkFile(it.name, it.absolutePath, it.length()) }
	}

	override suspend fun createZipArchive(packageName: String): File = withContext(ioDispatcher) {
		val details = appDetailsRepository.observeAppDetails(packageName).first()
			?: throw FileNotFoundException(packageName)
		val apks = getApkFiles(packageName)

		val dir = File(appContext.cacheDir, ARCHIVES_DIR).apply {
			deleteRecursively()
			mkdirs()
		}
		val safeVersion = details.versionName?.replace(UNSAFE_CHARS, "")?.ifEmpty { null } ?: "unknown"
		val zip = File(dir, "$packageName-$safeVersion-${details.versionCode}.zip")

		ZipOutputStream(zip.outputStream().buffered()).use { out ->
			apks.forEach { apk ->
				val source = File(apk.path)
				if (source.exists()) {
					out.putNextEntry(ZipEntry(apk.name).apply { time = source.lastModified() })
					source.inputStream().buffered().use { it.copyTo(out) }
					out.closeEntry()
				}
			}
			val info = buildString {
				appendLine("Package: ${details.packageName}")
				appendLine("Name: ${details.name}")
				appendLine("Version Name: ${details.versionName}")
				appendLine("Version Code: ${details.versionCode}")
				appendLine("Signature: ${details.signature}")
				appendLine("Installer Package: ${details.installerPackage}")
				appendLine("Min SDK: ${details.minSdk}")
				append("Target SDK: ${details.targetSdk}")
			}
			out.putNextEntry(ZipEntry("info.txt").apply { time = System.currentTimeMillis() })
			out.write(info.toByteArray(Charsets.UTF_8))
			out.closeEntry()
		}
		zip
	}

	private companion object {
		/** Must match the `cache-path` entry in provider_paths.xml. */
		const val ARCHIVES_DIR = "archives"
		val UNSAFE_CHARS = Regex("[^A-Za-z0-9._-]")
	}
}
