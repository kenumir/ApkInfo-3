plugins {
	alias(libs.plugins.android.library)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.ksp)
}

android {
	namespace = "com.wt.apkinfo.core.ui"
	compileSdk {
		version = release(37)
	}

	defaultConfig {
		minSdk = 24
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	buildFeatures {
		compose = true
	}
	lint {
		disable += setOf("MissingTranslation")
	}
	testOptions {
		unitTests.isReturnDefaultValues = true
	}
}

composeCompiler {
	stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose-stability.conf"))
}

// Presentation layer: depends on the domain only, never on :core:data.
dependencies {
	api(project(":core:domain"))
	api(platform(libs.androidx.compose.bom))
	api(libs.androidx.core.ktx)
	api(libs.androidx.compose.foundation)
	api(libs.androidx.compose.ui)
	api(libs.androidx.lifecycle.viewmodel.compose)
	api(libs.androidx.lifecycle.runtime.compose)
	api(libs.kotlinx.coroutines.android)
	implementation(libs.hilt.android)
	ksp(libs.hilt.compiler)

	testImplementation(libs.junit)
	testImplementation(libs.kotlinx.coroutines.test)
}
