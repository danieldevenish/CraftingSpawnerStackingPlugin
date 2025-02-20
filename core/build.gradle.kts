plugins {
    id("convention.paper-project")
}

repositories {
    maven("https://repo.extendedclip.com/releases/")
    maven("https://repo.auxilor.io/repository/maven-public/")
    maven("https://repo.nexomc.com/releases")
    maven("https://maven.devs.beer/")
}

dependencies {
    implementation(libs.commandapi)
    implementation(libs.commandapi.kotlin)
    implementation(libs.configurate.yaml)
    implementation(libs.configurate.kotlin)
    implementation(libs.inventoryFramework)
    compileOnly(libs.placeholderapi)
    compileOnly(libs.eco)
    compileOnly(libs.eco.armor)
    compileOnly(libs.nexo)
    compileOnly(libs.itemsAdder)
}
