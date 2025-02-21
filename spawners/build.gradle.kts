import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("convention.paper-plugin")
}

version = "1.0.1-SNAPSHOT"

repositories {
    maven("https://repo.extendedclip.com/releases/")
    maven("https://repo.auxilor.io/repository/maven-public/")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.nexomc.com/releases")
}

dependencies {
    implementation(project(":core"))

    implementation(libs.mysql)

    implementation(libs.commandapi)
    implementation(libs.commandapi.kotlin)

    implementation(libs.configurate.yaml)
    implementation(libs.configurate.kotlin)
    implementation(libs.inventoryFramework)
    compileOnly(libs.placeholderapi)

    compileOnly(libs.eco)
    compileOnly(libs.eco.armor)
    compileOnly(libs.eco.mobs)
    compileOnly(libs.mythicmobs)
    compileOnly(libs.nexo)
}

tasks {
    shadowJar {
        relocate("dev.jorel.commandapi", "wtf.nucker.customspawners.shade.commandapi")
    }
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
    version = getVersion().toString()
    serverDependencies {
        register("CustomCore") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
        register("PlaceholderAPI") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
        register("eco") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
    }
}