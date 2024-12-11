plugins {
    id("convention.paper-plugin")
}

dependencies {
    implementation(libs.configurate.yaml)
}

paper {
    name = "CustomSpawners"
    main = "wtf.nucker.customspawners.CustomSpawners"
}