import java.util.Properties

plugins {
	alias(libs.plugins.android.library)
}

val secrets = Properties().apply {
	rootProject.file("secrets.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

android {
	namespace = "com.wt.userinfo"
	compileSdk {
		version = release(37)
	}

	defaultConfig {
		minSdk = 24
		buildConfigField("String", "API_SECRET", "\"${secrets.getProperty("API_SECRET", "")}\"")
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	buildFeatures {
		buildConfig = true
	}
}

dependencies {
	implementation(libs.androidx.core.ktx)
	implementation(libs.kotlinx.coroutines.android)
	implementation(libs.installreferrer)
}
