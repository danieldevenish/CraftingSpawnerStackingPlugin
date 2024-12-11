package wtf.nucker.customspawners

import org.bukkit.plugin.java.JavaPlugin
import revxrsal.commands.bukkit.BukkitCommandHandler
import revxrsal.commands.bukkit.brigadier
import wtf.nucker.customspawners.command.EctoplasmCommand
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig

class CustomSpawners : JavaPlugin() {

	private lateinit var config: SettingsConfig
	private lateinit var commandManager: BukkitCommandHandler

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")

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
	}
}