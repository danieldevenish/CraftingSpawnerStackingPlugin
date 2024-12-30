plugins {
    id("convention.paper-plugin")
}

repositories {
    maven("https://repo.auxilor.io/repository/maven-public/")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.lamp.common)
    implementation(libs.lamp.bukkit)
    implementation(libs.lamp.brigadier)
    implementation(libs.inventoryFramework)
    implementation(libs.ecoitems)
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
}