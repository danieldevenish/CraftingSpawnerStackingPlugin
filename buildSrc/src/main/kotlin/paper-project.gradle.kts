package convention

plugins {
	id("convention.kotlin-jvm")
	id("io.papermc.paperweight.userdev")
}

repositories {
	maven("https://papermc.io/repo/repository/maven-public/")
}

dependencies {
	paperweight.paperDevBundle("1.21.7-R0.1-SNAPSHOT")
}

tasks {
	assemble {
		dependsOn(tasks.reobfJar)
	}
}