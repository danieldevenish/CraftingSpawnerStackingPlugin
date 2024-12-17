package wtf.nucker.customspawners.spawners

import org.bukkit.Bukkit
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.data.storage.DataStorage

class SpawnerManager(plugin: CustomSpawners, private val storage: DataStorage, private val config: SettingsConfig) {

	private val spawnersConfig = ConfigManager.retrieveLoaderYaml("spawners.yml").load()
	private val spawners: List<Spawner> = storage.getAllSpawnerData()
		.map {
			Spawner(
				it.type,
				spawnersConfig.node(it.type).get(SpawnerConfig::class.java)!!,
				it.location.block
			)
		}

	init {
		Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			spawners.forEach { spawner ->
				if(spawner.checkTrigger()) {
					Bukkit.getScheduler().runTask(plugin, Runnable {
						spawner.trigger()
					})
				}
			}
		}, 0L, config.taskFrequency)
	}
}