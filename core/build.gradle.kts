plugins {
    id("convention.paper-project")
}

repositories {
    maven("https://repo.extendedclip.com/releases/")
    maven("https://repo.auxilor.io/repository/maven-public/")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.configurate.kotlin)
    implementation(libs.inventoryFramework)
    compileOnly(libs.placeholderapi)
    compileOnly(libs.eco)
}
