package wtf.nucker.customspawners.spawners

import org.bukkit.block.Block
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.util.WeightedRandomPicker
import kotlin.time.Duration.Companion.seconds

class Spawner(private val id: String, private val settings: SpawnerConfig, private val block: Block) {

	private var lastTrigger: Long = -1

	init {
		trigger()
	}

	internal fun checkTrigger(): Boolean {
		if(System.currentTimeMillis() - lastTrigger >= settings.spawnRate.seconds.inWholeMilliseconds) {
			if(!block.hasMetadata("spawner-$id")) {
				// TODO: break block
				return false
			}
			return true
		}
		return false
	}

	internal fun trigger() {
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
		lastTrigger = System.currentTimeMillis()
	}

	private fun runSpawn(spawn: SpawnerConfig.SpawnConfig) {
		println("Spawning " + spawn.id)
	}
}