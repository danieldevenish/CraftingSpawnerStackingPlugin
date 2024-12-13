package wtf.nucker.customspawners

import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.bukkit.BukkitCommandHandler
import revxrsal.commands.bukkit.brigadier
import wtf.nucker.customspawners.command.EctoplasmCommand
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.data.storage.YamlStorage

class CustomSpawners : JavaPlugin() {

	private lateinit var config: SettingsConfig
	private lateinit var storage: DataStorage
	private lateinit var commandManager: BukkitCommandHandler

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")

		when(config.storage.type) {
			"yml" -> storage = YamlStorage()
			else -> throw IllegalArgumentException("Unable to find data storage type ${config.storage.type}")
		}

		commands()
	}

	private fun commands() {
		commandManager = BukkitCommandHandler.create(this)

		commandManager.register(
			EctoplasmCommand(),
		)

		commandManager.enableAdventure()
		commandManager.brigadier {
			register()
		}
		commandManager.registerBrigadier()

		when(config.storage.type) {
			"yml" -> storage = YamlStorage()
			else -> throw IllegalArgumentException("Unable to find data storage type ${config.storage.type}")
		}
	}
}