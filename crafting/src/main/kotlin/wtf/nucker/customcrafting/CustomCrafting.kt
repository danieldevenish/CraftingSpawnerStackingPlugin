package wtf.nucker.customcrafting

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.customcrafting.command.CraftCommand
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.data.storage.YamlStorage
import java.nio.file.Path

class CustomCrafting : JavaPlugin() {

	companion object {
		val CONFIG_FOLDER: Path = Path.of(Bukkit.getPluginsFolder().absolutePath, "CustomCrafting")
	}

	private lateinit var storage: DataStorage

	override fun onLoad() {
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		commands()

		storage = YamlStorage()
	}

	override fun onDisable() {
		CommandAPI.onDisable()
	}

	private fun commands() {
		CommandAPI.onEnable()
		CraftCommand()
	}
}