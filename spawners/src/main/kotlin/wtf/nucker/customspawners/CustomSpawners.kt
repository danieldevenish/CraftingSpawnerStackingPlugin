package wtf.nucker.customspawners

import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig

class CustomSpawners : JavaPlugin() {

	private lateinit var config: SettingsConfig

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")
	}
}