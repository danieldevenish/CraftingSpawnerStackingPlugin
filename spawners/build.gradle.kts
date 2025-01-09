import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("convention.paper-plugin")
}

repositories {
    maven("https://repo.auxilor.io/repository/maven-public/")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.configurate.kotlin)
    implementation(libs.lamp.common)
    implementation(libs.lamp.bukkit)
    implementation(libs.lamp.brigadier)
    implementation(libs.inventoryFramework)
    compileOnly(libs.eco)
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
    serverDependencies {
        register("eco") {
            required = false
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
        }
    }
}