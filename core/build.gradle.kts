plugins {
    id("convention.paper-project")
}

repositories {
    maven("https://repo.extendedclip.com/releases/")
}

dependencies {
    implementation(libs.configurate.yaml)
    implementation(libs.configurate.kotlin)
    compileOnly(libs.placeholderapi)
}
