plugins {
	alias(libs.plugins.android.library)
	alias(libs.plugins.ksp)
}

android {
	namespace = "com.wt.apkinfo.core.di"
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
}

// Composition root: the only module that knows both the presentation and the data implementations.
dependencies {
	api(project(":core:ui"))
	implementation(project(":core:data"))
	api(libs.hilt.android)
	ksp(libs.hilt.compiler)
}
