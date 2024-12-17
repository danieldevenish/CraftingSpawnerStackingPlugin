package wtf.nucker.customspawners.spawners

import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.data.storage.DataStorage

class SpawnerManager(private val plugin: CustomSpawners, private val storage: DataStorage) {

	private val spawnersConfig = ConfigManager.retrieveLoaderYaml("spawners.yml").load()
	private val spawners: Map<String, Spawner>

	init {
		storage.getAllSpawnerData().forEach { (id, data) ->

		}
	}

}