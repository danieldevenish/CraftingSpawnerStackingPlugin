package wtf.nucker.customspawners

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.command.SpawnerCommand
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.data.storage.SqlDataStorage
import wtf.nucker.customspawners.data.storage.YamlStorage
import wtf.nucker.customspawners.papi.SpawnerPAPIExpansion
import wtf.nucker.customspawners.spawners.SpawnerManager
import java.nio.file.Path

class CustomSpawners : JavaPlugin() {

	companion object {
		val CONFIG_FOLDER: Path = Path.of(Bukkit.getPluginsFolder().absolutePath, "CustomSpawners")
	}

	private lateinit var config: SettingsConfig
	private lateinit var messages: MessagesConfig
	private lateinit var storage: DataStorage

	private lateinit var boosterManager: BoosterManager
	private lateinit var spawnerManager: SpawnerManager

	override fun onLoad() {
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml", CONFIG_FOLDER)
		messages = ConfigManager.loadConfig<MessagesConfig>("messages.yml", CONFIG_FOLDER)

		storage = when(config.storage.type) {
			"yaml" -> YamlStorage()
			"mysql" -> SqlDataStorage(config.storage)
			else -> throw IllegalArgumentException("Unable to find data storage type ${config.storage.type}")
		}

		if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			SpawnerPAPIExpansion(this, storage).register()
		}

		boosterManager = BoosterManager()
		spawnerManager = SpawnerManager(this, storage, boosterManager, config, messages)

		commands()
	}

	override fun onDisable() {
        spawnerManager.manageShutdown()
		CommandAPI.onDisable()
	}

	private fun commands() {
		CommandAPI.onEnable()
		SpawnerCommand(this, spawnerManager, storage, config.menus.infusionMenu, messages, boosterManager)
	}

	fun reloadConfigs() {
		config = ConfigManager.loadConfig("config.yml", CONFIG_FOLDER)
		messages = ConfigManager.loadConfig("messages.yml", CONFIG_FOLDER)
		if(storage is YamlStorage) {
			(storage as YamlStorage).reload()
		}
		spawnerManager.reloadConfigs()
		boosterManager.reloadConfig()
	}
}