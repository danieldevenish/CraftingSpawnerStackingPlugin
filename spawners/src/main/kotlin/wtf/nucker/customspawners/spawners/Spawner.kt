package wtf.nucker.customspawners.spawners

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.EntityType
import org.bukkit.inventory.ItemStack
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.util.Area3D
import wtf.nucker.customspawners.util.CuboidArea
import wtf.nucker.customspawners.util.SphericalArea
import wtf.nucker.customspawners.util.WeightedRandomPicker
import kotlin.time.Duration.Companion.seconds

class Spawner(private val id: String, private val settings: SpawnerConfig, val block: Block) {

	private var lastTrigger: Long = -1

	private val area: Area3D = if(settings.spawnArea.type == SpawnerConfig.SpawnAreaType.SQUARE) {
		CuboidArea.createCuboidFromCenter(block.location, settings.spawnArea.blocksAround, settings.spawnArea.blocksAbove, settings.spawnArea.blocksAround)
	} else {
		SphericalArea(block.location, settings.spawnArea.blocksAround)
	}

	init {
		trigger()
	}

	internal fun checkTrigger(): Boolean {
		if(System.currentTimeMillis() - lastTrigger >= settings.spawnRate.seconds.inWholeMilliseconds) {

			val mobs = Bukkit.getScheduler().callSyncMethod(Bukkit.getPluginManager().plugins.first()) { block.world.getNearbyEntities(area.toBoundingBox()) }.get()
			if(mobs.count() >= settings.maxMobs) return false
			val blocks = area.collateBlocks()

			if(blocks.none { it.type in settings.conditions.mustIncludeBlocks } && settings.conditions.mustIncludeBlocks.isNotEmpty()) return false

			if(blocks.any { it.type in settings.conditions.mustExcludeBlocks }) return false

			settings.conditions.yRanges
				.map { it.replace(" ", "") }
				.map { it.split("y") }
				.forEach {
					val y = block.y
					val left = it[0]
					val right = it[1]

					val leftResult = if(left.takeLast(1) == "=") {
						val number = left.take(left.count() - 2).toInt()
						when(left.takeLast(2)) {
							"<=" -> number <= y
							">=" -> number >= y
							else -> true
						}
					} else {
						val number = left.take(left.count() - 1).toInt()
						println("left")
						println(number)
						println(left.takeLast(1))
						when(left.takeLast(1)) {
							"<" -> number < y
							">" -> number > y
							else -> true
						}
					}

					val rightResult = if(right[1] == '=') {
						val number = right.takeLast(right.count() - 2).toInt()
						when(right.take(2)) {
							"<=" -> number <= y
							">=" -> number >= y
							else -> true
						}
					} else {
						val number = right.takeLast(right.count() - 1).toInt()
						println("right")
						println(number)
						println(right.take(1))
						when(right.take(1)) {
							"<" -> y < number
							">" -> y > number
							else -> true
						}
					}

					if(!(leftResult && rightResult)) return@checkTrigger false
				}

			if(block.biome.key.namespace !in settings.conditions.biomeType && settings.conditions.biomeType.isNotEmpty()) return false
			if(block.world.name !in settings.conditions.worlds && settings.conditions.worlds.isNotEmpty()) return false

			return true
		}
		return false
	}

	internal fun trigger() {
		for (i in 1..settings.spawnQuantity) {
			lastTrigger = System.currentTimeMillis()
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
	}

	private fun runSpawn(spawn: SpawnerConfig.SpawnConfig) {
		val location = area.generateRandomLocation()

		if(spawn.type == SpawnerConfig.SpawnEntityType.MOB) {
			location.world.spawnEntity(location, EntityType.valueOf(spawn.id))
		} else {
			location.world.dropItemNaturally(location, ItemStack(Material.valueOf(spawn.id)))
		}
	}
}