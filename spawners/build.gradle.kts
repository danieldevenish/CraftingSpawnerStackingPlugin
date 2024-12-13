plugins {
    id("convention.paper-plugin")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.lamp.common)
    implementation(libs.lamp.bukkit)
    implementation(libs.lamp.brigadier)
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
}