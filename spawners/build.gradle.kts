plugins {
    id("convention.paper-plugin")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.lamp.common)
    implementation(libs.lamp.bukkit)
    implementation(libs.lamp.brigadier)
    implementation(libs.inventoryFramework)
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
}