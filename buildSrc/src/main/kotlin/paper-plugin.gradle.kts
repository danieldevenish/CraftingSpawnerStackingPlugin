package convention

import net.minecrell.pluginyml.bukkit.BukkitPluginDescription

plugins {
	id("convention.paper-project")
	id("net.minecrell.plugin-yml.paper")
	id("xyz.jpenilla.run-paper")
}

repositories {
	maven("https://repo.codemc.org/repository/maven-public/")
}

paper {
	load = BukkitPluginDescription.PluginLoadOrder.POSTWORLD
	apiVersion = "1.19"

	name = getName()
	version = getVersion().toString()
	authors = listOf("Nucker")
	website = "nucker.me"
	prefix = getName()
}