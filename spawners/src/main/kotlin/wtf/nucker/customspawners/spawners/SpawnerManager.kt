package wtf.nucker.customspawners.spawners

import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SpawnerConfig

class SpawnerManager(private val plugin: CustomSpawners) {

	private val spawnersConfig = ConfigManager.retrieveLoaderYaml("spawners.yml").load()
//	private val spawners: Map<String, CustomSpawner> = spawnersConfig.childrenList()
//		.map { it.key().toString() to it.get(SpawnerConfig::class.java)!! }
//		.associate { it.first to CustomSpawner(it.first, it.second, plugin) }

}