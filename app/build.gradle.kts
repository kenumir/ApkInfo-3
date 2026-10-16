import java.util.Properties

plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.bugsnag)
	alias(libs.plugins.ksp)
	alias(libs.plugins.hilt)
}

val appVersionName = providers.gradleProperty("APP_VERSION_NAME").get()
val appVersionCode = providers.gradleProperty("APP_VERSION_CODE").get().toInt()

val secrets = Properties().apply {
	rootProject.file("secrets.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

val translatedLocales: List<String> = rootProject.file("core/ui/src/main/res")
	.listFiles { dir -> dir.name.startsWith("values-") && dir.resolve("strings.xml").exists() }
	.orEmpty()
	.map { it.name.removePrefix("values-") }
	.plus(listOf("en", "in", "he"))
	.sorted()

android {
	namespace = "com.wt.apkinfo"
	compileSdk {
		version = release(37)
	}

	defaultConfig {
		applicationId = "com.wt.apkinfo"
		minSdk = 24
		targetSdk = 37
		versionCode = appVersionCode
		versionName = appVersionName
		buildConfigField("String", "APP_VERSION_NAME", "\"$appVersionName\"")
	}

	signingConfigs {
		fun signing(name: String, prefix: String) {
			val file = secrets.getProperty("${prefix}_STORE_FILE")?.let(rootProject::file)
			if (file?.exists() == true) {
				create(name) {
					storeFile = file
					storePassword = secrets.getProperty("${prefix}_STORE_PASSWORD")
					keyAlias = secrets.getProperty("${prefix}_KEY_ALIAS")
					keyPassword = secrets.getProperty("${prefix}_KEY_PASSWORD")
				}
			}
		}
		signing("sharedDebug", "DEBUG")
		signing("upload", "UPLOAD")
		signing("appSigning", "RELEASE")
	}

	buildTypes {
		debug {
			signingConfigs.findByName("sharedDebug")?.let { signingConfig = it }
		}
		release {
			isMinifyEnabled = true
			isShrinkResources = true
			// signingConfig ustawiany per flavor (gms -> upload key, apk -> app signing key)
			signingConfig = null
		}
	}

	flavorDimensions += "market"
	productFlavors {
		create("gms") {
			dimension = "market"
			buildConfigField("String", "BUILD_FOR_MARKET", "\"google\"")
			buildConfigField("boolean", "FEATURE_APK_EXPORT", "false")
			signingConfigs.findByName("upload")?.let { signingConfig = it }
		}
		create("apk") {
			dimension = "market"
			versionCode = appVersionCode * 1000
			buildConfigField("String", "BUILD_FOR_MARKET", "\"apk\"")
			buildConfigField("boolean", "FEATURE_APK_EXPORT", "true")
			signingConfigs.findByName("appSigning")?.let { signingConfig = it }
		}
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	buildFeatures {
		compose = true
		buildConfig = true
	}
	androidResources {
		// Every language translated in :core:ui (values-xx folders with strings.xml) + legacy aliases.
		localeFilters += translatedLocales
	}
	lint {
		disable += setOf("MissingTranslation", "NotificationPermission")
	}
}

composeCompiler {
	stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose-stability.conf"))
}

bugsnag {
	uploadNdkMappings = false
	// -PskipBugsnagUpload: release build without uploading the R8 mapping / build report to Bugsnag
	val upload = !providers.gradleProperty("skipBugsnagUpload").isPresent
	uploadJvmMappings = upload
	reportBuilds = upload
}

dependencies {
	implementation(project(":core:di"))
	implementation(project(":userinfo"))
	implementation(libs.androidx.activity.compose)
	implementation(libs.androidx.compose.material3)
	implementation(libs.androidx.navigation3.runtime)
	implementation(libs.androidx.navigation3.ui)
	implementation(libs.androidx.lifecycle.viewmodel.navigation3)
	implementation(libs.hilt.android)
	implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
	ksp(libs.hilt.compiler)
	implementation(libs.androidx.compose.ui.tooling.preview)
	debugImplementation(libs.androidx.compose.ui.tooling)
}
