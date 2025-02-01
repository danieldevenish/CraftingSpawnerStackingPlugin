package wtf.nucker.customcrafting

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.data.storage.YamlStorage

class CustomCrafting : JavaPlugin() {

	private lateinit var storage: DataStorage

	override fun onLoad() {
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		CommandAPI.onEnable()

		storage = YamlStorage()
	}

	override fun onDisable() {
		CommandAPI.onDisable()
	}
}