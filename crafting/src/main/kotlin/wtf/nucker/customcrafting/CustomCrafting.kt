package wtf.nucker.customcrafting

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import org.bukkit.plugin.java.JavaPlugin

class CustomCrafting : JavaPlugin() {

	override fun onLoad() {
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		CommandAPI.onEnable()
	}

	override fun onDisable() {
		CommandAPI.onDisable()
	}
}