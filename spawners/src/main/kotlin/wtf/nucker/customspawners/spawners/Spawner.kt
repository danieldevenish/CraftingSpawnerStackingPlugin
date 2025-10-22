package wtf.nucker.customspawners.spawners

import com.nexomc.nexo.api.NexoItems
import com.willfp.eco.core.items.Items
import com.willfp.ecoarmor.sets.ArmorSets
import com.willfp.ecoarmor.sets.ArmorSlot
import com.willfp.ecomobs.mob.EcoMobs
import io.lumine.mythic.bukkit.BukkitAdapter
import io.lumine.mythic.bukkit.MythicBukkit
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.OfflinePlayer
import org.bukkit.block.Block
import org.bukkit.entity.Display
import org.bukkit.entity.EntityType
import org.bukkit.entity.TextDisplay
import org.bukkit.inventory.ItemStack
import wtf.nucker.core.ComponentsKt.placeholder
import wtf.nucker.customspawners.booster.Booster
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.util.Area3D
import wtf.nucker.customspawners.util.CuboidArea
import wtf.nucker.customspawners.util.SphericalArea
import wtf.nucker.customspawners.util.WeightedRandomPicker
import kotlin.math.round
import kotlin.time.Duration.Companion.seconds

class Spawner(val id: String, settings: SpawnerConfig, val block: Block, val placedBy: OfflinePlayer, enableHologram: Boolean, stacking: Int) {

	var lastTrigger: Long = -1
		private set

    var booster: Booster? = null
		set(value) {
			field = value
			boosterSet = System.currentTimeMillis()
		}
	var boosterSet: Long = System.currentTimeMillis()
		internal set

    val boosterModifier
        get() = if(System.currentTimeMillis() - boosterSet <  (booster?.duration?.seconds?.inWholeMilliseconds ?: 0)) {
            booster?.quantityModifier ?: 1.0 // booster rate, or 1 (no change) if no booster
        } else { // 1.0 (no change) if booster has expired
            1.0.also { booster = null }
        }

    // Spawn quantity, multiplied by the amount of stacking, modified by the booster modifier if it exists and not expired
    val spawnAmount
        get() = round(settings.spawnQuantity.toDouble() * stackAmount.toDouble() * boosterModifier).toInt()

  var enableHologram: Boolean = enableHologram
		set(value) {
			field = value
			if(field) {
				hologram = generateHologram()
			} else {
				hologram.remove()
			}
		}

	internal var settings: SpawnerConfig = settings
		set(value) {
			field = value
			hologram = generateHologram()
		}

    var stackAmount: Int = stacking
        internal set(value) {
            field = value
            hologram = generateHologram()
        }


    internal var hologram = generateHologram()

	private val area: Area3D = if(settings.spawnArea.type == SpawnerConfig.SpawnAreaType.SQUARE) {
		CuboidArea.createCuboidFromBottomCenter(
			block.location.add(.0, 1.0, .0),
			settings.spawnArea.blocksAround,
			settings.spawnArea.blocksAbove,
			settings.spawnArea.blocksAround
		)
	} else {
		SphericalArea(block.location, settings.spawnArea.blocksAround)
	}

	init {
		trigger()
	}

	private fun generateHologram(): TextDisplay {
		@Suppress("UNNECESSARY_SAFE_CALL") // Hologram is null when first initialized using this function
		hologram?.remove()
		return block.location.world.spawn(
			block.location.toCenterLocation().add(0.0, settings.hologramText.count().toDouble() / 4, 0.0),
			TextDisplay::class.java
		).apply {
			text(Component.join(
				JoinConfiguration.newlines(),
				settings.hologramText.map { it.placeholder("spawner_stacking", stackAmount) }
			))
			billboard = Display.Billboard.CENTER
			isSeeThrough = true
		}.also {
			if(!enableHologram) it.remove() // remove if hologram disabled TODO: Find better approach
		}
	}

	fun destroy() {
		if(block.type == Material.SPAWNER) {
			block.type = Material.AIR
		}
		hologram.remove()
	}

	internal fun checkTrigger(): Boolean {
		val boosterModifier = if(System.currentTimeMillis() - boosterSet < (booster?.duration?.seconds?.inWholeMilliseconds ?: 0)) {
			booster?.rateModifier ?: 1.0 // booster rate, or 1 (no change) if no booster
		} else 1.0 // 1.0 (no change) if booster has expired
		val rate = settings.spawnRate.seconds.inWholeSeconds / boosterModifier

		if(System.currentTimeMillis() - lastTrigger >= rate.seconds.inWholeMilliseconds) {
			val mobs = Bukkit.getScheduler().callSyncMethod(Bukkit.getPluginManager().plugins.first()) { block.world.getNearbyEntities(area.toBoundingBox()) }.get()
			if(settings.maxMobs != 0 && mobs.count() >= settings.maxMobs) return false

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
						when(left.takeLast(1)) {
							"<" -> number < y
							">" -> number > y
							else -> true
						}
					}

					val rightResult = if(right[1] == '=') {
						val number = right.takeLast(right.count() - 2).toInt()
						when(right.take(2)) {
							"<=" -> y <= number
							">=" -> y >= number
							else -> true
						}
					} else {
						val number = right.takeLast(right.count() - 1).toInt()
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
			if(!block.chunk.isLoaded) return false
			val nearbyPlayers = Bukkit
				.getScheduler()
				.callSyncMethod(Bukkit.getPluginManager().plugins.first()) { block.location.getNearbyPlayers(15.0) }.get()
			return !nearbyPlayers.isEmpty()
		}
		return false
	}

	internal fun trigger() {
		for (i in 1..spawnAmount) {
			val spawns: MutableMap<Double, List<SpawnerConfig.SpawnConfig>> = mutableMapOf()

			settings.spawns.forEach {
				if(it.group == "") {
					spawns[it.chance] = listOf(it)
				}
			}

			settings.groupChances.forEach { (id, chance) ->
				val subSpawns = settings.spawns.filter { it.group == id }
				spawns[chance] = subSpawns
			}

			val toSpawn = WeightedRandomPicker.pickRandom(spawns.map { it.value to it.key }.toMap())
			toSpawn.forEach { runSpawn(it) }
		}
		lastTrigger = System.currentTimeMillis()
	}

	private fun runSpawn(spawn: SpawnerConfig.SpawnConfig) {
		var location: Location
		do {
			location = area.generateRandomLocation()
		} while (location.block.isSolid && location.clone().add(0.0, 1.0, 0.0).block.isSolid)

		when(spawn.type) {
			SpawnerConfig.SpawnEntityType.MOB -> location.world.spawnEntity(location, EntityType.valueOf(spawn.id))
			SpawnerConfig.SpawnEntityType.ECO_MOBS -> EcoMobs.getByID(spawn.id)!!.spawn(location, com.willfp.ecomobs.mob.SpawnReason.NATURAL)
			SpawnerConfig.SpawnEntityType.MYTHIC_MOB -> run {
				val mob = MythicBukkit.inst().mobManager.getMythicMob(spawn.id).orElse(null)!!
				mob.spawn(BukkitAdapter.adapt(location), 1.0)
			}
			SpawnerConfig.SpawnEntityType.ITEM -> location.world.dropItemNaturally(location, ItemStack(Material.valueOf(spawn.id)))
			SpawnerConfig.SpawnEntityType.ECO_ITEM -> location.world.dropItemNaturally(location, Items.lookup(spawn.id).item)
			SpawnerConfig.SpawnEntityType.ECO_ARMOR -> run {
				ArmorSlot.entries.forEach {
					location.world.dropItemNaturally(location, ArmorSets.getByID(spawn.id)!!.getItemStack(it))
				}
			}
			SpawnerConfig.SpawnEntityType.NEXO_ITEM -> location.world.dropItemNaturally(location, NexoItems.itemFromId(spawn.id)?.build()!!)
		}
	}
}