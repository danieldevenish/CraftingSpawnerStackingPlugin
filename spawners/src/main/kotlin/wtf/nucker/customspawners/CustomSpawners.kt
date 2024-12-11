package wtf.nucker.customspawners

import org.bukkit.plugin.java.JavaPlugin
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.data.storage.YamlStorage

class CustomSpawners : JavaPlugin() {

	private lateinit var config: SettingsConfig
	private lateinit var storage: DataStorage

	override fun onEnable() {
		config = ConfigManager.loadConfig<SettingsConfig>("config.yml")

		when(config.storage.type) {
			"yml" -> storage = YamlStorage()
			else -> throw IllegalArgumentException("Unable to find data storage type ${config.storage.type}")
		}
	}
}