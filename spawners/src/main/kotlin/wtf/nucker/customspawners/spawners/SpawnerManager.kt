package wtf.nucker.customspawners.spawners

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.block.CreatureSpawner
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.SpawnerSpawnEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.data.SpawnerData
import wtf.nucker.customspawners.data.storage.DataStorage

class SpawnerManager(private val plugin: CustomSpawners, private val storage: DataStorage, config: SettingsConfig) : Listener {

	companion object {
		val SPAWNER_NAMESPACE = NamespacedKey("customspawners", "spawner")
	}

	private val spawnersConfigLoader = ConfigManager.retrieveLoaderYaml("spawners.yml")
	private var spawnersConfig = spawnersConfigLoader.load()
	private val spawners: MutableList<Spawner> = storage.getSpawnerData()
		.map {
			Spawner(
				it.type,
				spawnersConfig.node(it.type).get(SpawnerConfig::class.java)!!,
				it.location.block
			)
		}
		.toMutableList()

	init {
		// Template config
		spawnersConfigLoader.save(spawnersConfig)
		if(spawnersConfig.empty() || spawnersConfig.raw() == null) {
			spawnersConfig.node("example").set(SpawnerConfig(spawns = listOf(SpawnerConfig.SpawnConfig())))
			spawnersConfigLoader.save(spawnersConfig)
		}

		Bukkit.getServer().pluginManager.registerEvents(this, plugin)

		Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			val spawnersToTrigger = spawners
				.filter { it.checkTrigger() }
			val execution = Bukkit.getScheduler().callSyncMethod(plugin) { spawnersToTrigger.forEach { it.trigger() } }
			execution.get()
		}, 0L, config.taskFrequency * 20)
	}

	fun generateSpawnerItem(name: String): ItemStack? {
		if(spawnersConfig.node(name).isNull) return null
		val item = ItemStack(Material.SPAWNER)
		item.editMeta {
			it.itemName(Component.text(name, NamedTextColor.LIGHT_PURPLE))
			it.persistentDataContainer.set(SPAWNER_NAMESPACE, PersistentDataType.STRING, name)
		}
		return item
	}

	fun reloadConfigs() {
		spawnersConfig = spawnersConfigLoader.load()
		spawners.forEach {
			it.settings = spawnersConfig.node(it.id).get(SpawnerConfig::class.java)!!
		}
	}

	@EventHandler
	fun blockPlaceEvent(event: BlockPlaceEvent) {
		val item = event.itemInHand
		if(!item.hasItemMeta()) return
		if(!item.itemMeta.persistentDataContainer.has(SPAWNER_NAMESPACE)) return

		val type = item.itemMeta.persistentDataContainer.get(SPAWNER_NAMESPACE, PersistentDataType.STRING)!!
		val config = spawnersConfig.node(type).get(SpawnerConfig::class.java)!!

		val spawnerState = event.block.state as? CreatureSpawner ?: return
		spawnerState.setSpawnedItem(config.headItem)
		spawnerState.update()

		val data = SpawnerData(event.block.location, type)
		storage.addSpawnerData(data)
		spawners.add(Spawner(type, config, event.block))
	}

	@EventHandler
	fun blockBreakEvent(event: BlockBreakEvent) {
		spawners
			.toList() // copy list
			.filter { it.block.location == event.block.location }
			.forEach {
				spawners.remove(it)
			}
	}

	@EventHandler
	fun spawnerSpawnEvent(event: SpawnerSpawnEvent) {
		if(spawners.none { it.block.location == event.spawner?.location }) return
		event.isCancelled = true
	}
}