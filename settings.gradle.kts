rootProject.name = "CraftingSpawnerStackingPlugin"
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

include(":spawners")
