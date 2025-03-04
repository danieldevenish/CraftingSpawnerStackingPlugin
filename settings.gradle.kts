plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}
rootProject.name = "CraftingSpawnerStackingPlugin"
gradle.extra["unifiedVersion"] = "1.1.0-SNAPSHOT"
dependencyResolutionManagement {
	@Suppress("UnstableApiUsage")
	repositories {
		mavenCentral()
	}
	versionCatalogs {
		register("libs") {
			from(files("./libs.versions.toml"))
		}
	}
}

include("spawners")
include("core")
include("crafting")
include("stacking")
