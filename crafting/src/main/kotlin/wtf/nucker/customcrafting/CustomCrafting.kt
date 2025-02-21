package wtf.nucker.customcrafting

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.customcrafting.command.CraftCommand
import wtf.nucker.customcrafting.config.MessagesConfig
import wtf.nucker.customcrafting.config.SettingsConfig
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.data.storage.YamlStorage
import wtf.nucker.customcrafting.papi.CraftingPAPIExpansion
import wtf.nucker.customcrafting.recipe.RecipeManager
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.notExists

class CustomCrafting : JavaPlugin() {

	companion object {
		val CONFIG_FOLDER: Path = Path.of(Bukkit.getPluginsFolder().absolutePath, "CustomCrafting")
	}

	private lateinit var storage: DataStorage
	private lateinit var settings: SettingsConfig
	private lateinit var messages: MessagesConfig
	private lateinit var recipeManager: RecipeManager

	override fun onLoad() {
		if(CONFIG_FOLDER.notExists()) Files.createDirectory(CONFIG_FOLDER)
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		storage = YamlStorage()
		recipeManager = RecipeManager()
		settings = ConfigManager.loadConfig<SettingsConfig>("config.yml", CONFIG_FOLDER)
		messages = ConfigManager.loadConfig<MessagesConfig>("messages.yml", CONFIG_FOLDER)

		commands()

		if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			CraftingPAPIExpansion(this, storage).register()
		}
	}

	override fun onDisable() {
		CommandAPI.onDisable()
	}

	private fun commands() {
		CommandAPI.onEnable()
		CraftCommand(recipeManager, storage, settings, messages)
	}
}