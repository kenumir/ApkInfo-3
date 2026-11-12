plugins {
	alias(libs.plugins.android.library)
}

android {
	namespace = "com.wt.apkinfo.core.data"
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

dependencies {
	api(project(":core:domain"))
	implementation(libs.androidx.core.ktx)
	implementation(libs.kotlinx.coroutines.android)
	implementation(libs.bugsnag.android)

	testImplementation(libs.junit)
}
