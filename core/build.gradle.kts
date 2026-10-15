plugins {
	alias(libs.plugins.android.library)
	alias(libs.plugins.kotlin.compose)
}

android {
	namespace = "com.wt.apkinfo.core"
	compileSdk {
		version = release(37)
	}

	defaultConfig {
		minSdk = 24
		consumerProguardFiles("consumer-rules.pro")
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
}

dependencies {
	api(platform(libs.androidx.compose.bom))
	api(libs.androidx.core.ktx)
	api(libs.androidx.compose.foundation)
	api(libs.androidx.compose.ui)
	api(libs.androidx.lifecycle.viewmodel.compose)
	api(libs.androidx.lifecycle.runtime.compose)
	api(libs.kotlinx.coroutines.android)
	implementation(libs.bugsnag.android)

	testImplementation(libs.junit)
	testImplementation(libs.kotlinx.coroutines.test)
}
