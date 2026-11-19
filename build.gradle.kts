import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.process.ExecOperations
import java.util.Properties
import javax.inject.Inject

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
	alias(libs.plugins.android.application) apply false
	alias(libs.plugins.android.library) apply false
	alias(libs.plugins.kotlin.jvm) apply false
	alias(libs.plugins.kotlin.compose) apply false
	alias(libs.plugins.hilt) apply false
	alias(libs.plugins.ksp) apply false
}

/**
 * Uploads the R8 mapping and registers the build in Bugsnag through bugsnag-cli,
 * so production crashes are deobfuscated and the release shows up in the dashboard.
 * Replaces the Bugsnag Gradle plugin, which does not hook into AGP 9 builds.
 * API key, version and git revision are read by the CLI from the manifest and the repository.
 */
abstract class BugsnagUpload : DefaultTask() {
	@get:Inject abstract val exec: ExecOperations
	@get:InputFile abstract val manifest: RegularFileProperty
	@get:InputFile @get:Optional abstract val bundle: RegularFileProperty
	@get:InputFile @get:Optional abstract val mapping: RegularFileProperty
	@get:InputDirectory @get:Optional abstract val dex: DirectoryProperty
	@get:Internal abstract val repositoryDir: DirectoryProperty
	@get:Input abstract val cliPath: Property<String>

	@TaskAction
	fun upload() {
		val manifestArg = "--app-manifest=${manifest.get().asFile}"
		cli(
			if (bundle.isPresent) {
				listOf("upload", "android-aab", bundle.get().asFile.path)
			} else {
				listOf("upload", "android-proguard", mapping.get().asFile.path, manifestArg, "--dex-files=${dex.get().asFile}")
			}
		)
		cli(listOf("create-build", repositoryDir.get().asFile.path, manifestArg, "--release-stage=production"))
	}

	private fun cli(args: List<String>) {
		try {
			exec.exec { commandLine(listOf(cliPath.get()) + args) }
		} catch (e: Exception) {
			throw GradleException(
				"Bugsnag upload failed (${cliPath.get()} ${args.take(2).joinToString(" ")}). Set BUGSNAG_CLI in secrets.properties " +
					"to the bugsnag-cli executable, or build with -PskipBugsnagUpload.",
				e,
			)
		}
	}
}

// -PskipBugsnagUpload: release build without sending anything to Bugsnag (local tests, CI).
val bugsnagUploadEnabled = !providers.gradleProperty("skipBugsnagUpload").isPresent

// Path to bugsnag-cli: BUGSNAG_CLI in secrets.properties (Android Studio does not see shell-only PATH entries).
val bugsnagCli: String = Properties()
	.apply { rootProject.file("secrets.properties").takeIf { it.exists() }?.inputStream()?.use(::load) }
	.getProperty("BUGSNAG_CLI")
	?.takeIf { it.isNotBlank() }
	?: "bugsnag-cli"

subprojects {
	plugins.withId("com.android.application") {
		extensions.configure<ApplicationAndroidComponentsExtension> {
			onVariants(selector().withBuildType("release")) { variant ->
				if (!bugsnagUploadEnabled) return@onVariants
				val name = variant.name.replaceFirstChar(Char::uppercase)
				val manifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
				val repository = rootProject.layout.projectDirectory

				val uploadBundle = tasks.register<BugsnagUpload>("bugsnagUpload${name}Bundle") {
					this.manifest.set(manifest)
					bundle.set(variant.artifacts.get(SingleArtifact.BUNDLE))
					repositoryDir.set(repository)
					cliPath.set(bugsnagCli)
				}
				val uploadApk = tasks.register<BugsnagUpload>("bugsnagUpload${name}Apk") {
					this.manifest.set(manifest)
					mapping.set(variant.artifacts.get(SingleArtifact.OBFUSCATION_MAPPING_FILE))
					// shortcut: AGP has no public artifact for the R8 dex output; update the path if AGP moves it.
					dex.set(layout.buildDirectory.dir("intermediates/dex/${variant.name}/minify${name}WithR8"))
					repositoryDir.set(repository)
					cliPath.set(bugsnagCli)
				}
				tasks.matching { it.name == "bundle$name" }.configureEach { finalizedBy(uploadBundle) }
				tasks.matching { it.name == "assemble$name" }.configureEach { finalizedBy(uploadApk) }
			}
		}
	}
}
