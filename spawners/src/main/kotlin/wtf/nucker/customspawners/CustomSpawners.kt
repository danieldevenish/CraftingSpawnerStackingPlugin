package wtf.nucker.customspawners

import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.bukkit.BukkitCommandHandler
import revxrsal.commands.bukkit.brigadier
import wtf.nucker.customspawners.command.EctoplasmCommand
import wtf.nucker.customspawners.command.GenerateSpawnerCommand
import wtf.nucker.customspawners.command.ReloadCommand
import wtf.nucker.customspawners.command.SpawnerCommand
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.data.storage.YamlStorage
import wtf.nucker.customspawners.spawners.SpawnerManager

class CustomSpawners : JavaPlugin() {

	private lateinit var config: SettingsConfig
	private lateinit var storage: DataStorage

	private lateinit var spawnerManager: SpawnerManager

	private lateinit var commandManager: BukkitCommandHandler

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")

		when(config.storage.type) {
			"yaml" -> storage = YamlStorage()
			else -> throw IllegalArgumentException("Unable to find data storage type ${config.storage.type}")
		}

		spawnerManager = SpawnerManager(this, storage, config)

		commands()
	}

	private fun commands() {
		commandManager = BukkitCommandHandler.create(this)

		val spawnerCommand =
		commandManager.register(
			SpawnerCommand(spawnerManager),
			EctoplasmCommand(storage),
			GenerateSpawnerCommand(spawnerManager, storage),
			ReloadCommand(this)
		)

		commandManager.enableAdventure()
		commandManager.brigadier {
			register()
		}
		commandManager.registerBrigadier()
	}

	fun reloadConfigs() {
		config = ConfigManager.loadConfig("config.yml")
		if(storage is YamlStorage) {
			(storage as YamlStorage).reload()
		}
		spawnerManager.reloadConfigs()
	}
}