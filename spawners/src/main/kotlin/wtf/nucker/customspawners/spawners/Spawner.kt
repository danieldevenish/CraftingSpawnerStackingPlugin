package wtf.nucker.customspawners.spawners

import org.bukkit.block.Block
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.util.WeightedRandomPicker

class Spawner(private val settings: SpawnerConfig, block: Block) {

	var lastTrigger: Long = -1
		private set

	init {

	}

	fun trigger() {
		val groups: MutableMap<String, MutableList<SpawnerConfig.SpawnConfig>> = mutableMapOf()

		for (spawn in settings.spawns) {
			if(spawn.group == "") continue
			if(groups.containsKey(spawn.group)) {
				groups[spawn.group] = groups[spawn.group]!!.also { it.add(spawn) }
			} else {
				groups[spawn.group] = mutableListOf(spawn)
			}
		}

		if(groups.isEmpty()) {
			val weightedList: Map<SpawnerConfig.SpawnConfig, Double> = settings.spawns
				.associateWith { it.chance }
			val spawn = WeightedRandomPicker.pickRandom(weightedList)
			runSpawn(spawn)
		} else {
			val weightedGroups: Map<String, Double> = groups
				.map { it.key to it.value.first().chance }
				.toMap()
			val spawn = WeightedRandomPicker.pickRandom(weightedGroups)

			groups[spawn]!!.forEach {
				runSpawn(it)
			}
		}
	}

	private fun runSpawn(spawn: SpawnerConfig.SpawnConfig) {

	}
}