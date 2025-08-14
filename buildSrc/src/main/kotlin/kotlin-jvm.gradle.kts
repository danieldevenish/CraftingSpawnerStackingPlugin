package convention

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val unifiedVersion: String by gradle.extra
version = unifiedVersion

plugins {
	kotlin("jvm")
	id("com.gradleup.shadow")
}

repositories {
	mavenCentral()
	maven("https://jitpack.io")
}

kotlin {
	compilerOptions {
		jvmTarget.set(JvmTarget.JVM_21)
		javaParameters = true
	}
}

tasks {
	jar {
		enabled = false
	}

	build {
		dependsOn(shadowJar)
	}

	artifacts {
		archives(shadowJar)
	}

	shadowJar {
		archiveFileName.set("spawners-$version.jar")
	}

	javadoc {
		options.encoding = Charsets.UTF_8.name()
	}

	processResources {
		filteringCharset = Charsets.UTF_8.name()
	}
}
