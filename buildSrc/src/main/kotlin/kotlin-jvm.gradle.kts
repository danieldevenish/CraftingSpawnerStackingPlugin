package convention

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	kotlin("jvm")
	id("com.gradleup.shadow")
}

repositories {
	mavenCentral()
	maven("https://jitpack.io")
}

dependencies {
	implementation(kotlin("reflect"))
}

kotlin {
	compilerOptions {
		jvmTarget.set(JvmTarget.JVM_21)
	}
}

tasks {
	build {
		dependsOn(shadowJar)
	}

	javadoc {
		options.encoding = Charsets.UTF_8.name()
	}

	processResources {
		filteringCharset = Charsets.UTF_8.name()
	}
}
