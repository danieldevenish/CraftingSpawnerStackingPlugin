plugins {
	`kotlin-dsl`
}

kotlin {
	jvmToolchain(21)
}

//repositories {
//	mavenCentral()
//	gradlePluginPortal()
//}

dependencies {
	implementation(libs.kotlinGradlePlugin)
	implementation(libs.shadow)

	implementation(libs.userdev)
	implementation(libs.pluginyml)
	implementation(libs.runtask)
}
