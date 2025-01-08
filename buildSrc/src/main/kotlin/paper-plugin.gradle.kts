package convention

import net.minecrell.pluginyml.bukkit.BukkitPluginDescription

plugins {
	id("convention.kotlin-jvm")
	id("io.papermc.paperweight.userdev")
	id("net.minecrell.plugin-yml.paper")
	id("xyz.jpenilla.run-paper")
}

repositories {
	maven("https://papermc.io/repo/repository/maven-public/")
	maven("https://repo.codemc.org/repository/maven-public/")
}

dependencies {
	paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")
}

tasks {
	assemble {
		dependsOn(tasks.reobfJar)
	}
}

paper {
	load = BukkitPluginDescription.PluginLoadOrder.POSTWORLD
	apiVersion = "1.19"

	name = getName()
	version = getVersion().toString()
	authors = listOf("Minestars")
	website = "minestars.live"
	prefix = getName()
}