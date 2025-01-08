plugins {
    id("convention.paper-plugin")
}

repositories {
    maven("https://repo.auxilor.io/repository/maven-public/")
}

dependencies {
    implementation(libs.configurate.yaml)

    implementation(libs.commandapi)
    implementation(libs.commandapi.kotlin)

    implementation(libs.inventoryFramework)
    implementation(libs.ecoitems)
}

tasks {
    shadowJar {
        relocate("dev.jorel.commandapi", "wtf.nucker.customspawners.shade.commandapi")
    }
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
}