package wtf.nucker.customspawners.spawners

import com.willfp.eco.core.items.Items
import com.willfp.ecoarmor.sets.ArmorSets
import com.willfp.ecoarmor.sets.ArmorSlot
import com.willfp.ecomobs.mob.EcoMobs
import io.lumine.mythic.bukkit.MythicBukkit
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.block.CreatureSpawner
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.EntityType
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.SpawnerSpawnEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.core.ComponentsKt.placeholder
import wtf.nucker.core.ComponentsKt.placeholderAPI
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.data.SpawnerData
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.inventory.SpawnerMenu
import kotlin.jvm.optionals.getOrNull

class SpawnerManager(
	private val plugin: CustomSpawners,
	private val storage: DataStorage,
	private val boosterManager: BoosterManager,
	private val config: SettingsConfig,
	private val messages: MessagesConfig
) : Listener {

	companion object {
		val SPAWNER_NAMESPACE = NamespacedKey("customspawners", "spawner")
		val INFUSE_NAMESPACE = NamespacedKey("customspawners", "infuse")
	}

	private val spawnerConfigsManager: SpawnerConfigsManager = SpawnerConfigsManager()
	private var configs = spawnerConfigsManager.loadConfigs()
	private val spawners: MutableList<Spawner> = storage.getSpawnerData()
		.map {
			Spawner(
				it.type,
				configs[it.type]!!,
				it.location.block,
				Bukkit.getOfflinePlayer(it.placedBy),
				it.enableHologram,
				it.stacking
			)
		}
		.toMutableList()

	init {
		Bukkit.getServer().pluginManager.registerEvents(this, plugin)

		Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			val spawnersToTrigger = spawners
				.filter { it.checkTrigger() }
			val execution = Bukkit.getScheduler().callSyncMethod(plugin) { spawnersToTrigger.forEach { it.trigger() } }
			execution.get()
		}, 0L, config.taskFrequency * 20)
	}

    fun manageShutdown() {
        spawners.forEach {
            updateSpawner(it)
            it.hologram.remove()
        }
    }

	fun spawnerData(): List<Spawner> = spawners

	fun generateSpawnerItem(id: String, settings: SpawnerConfig?): ItemStack? {
		if(configs[id] == null) return null
		val item = ItemStack(Material.SPAWNER)
		item.editMeta {
			it.itemName(settings?.itemName ?: Component.text("$id spawner"))
			settings?.itemLore
				?.map { it.decoration(TextDecoration.ITALIC, false) }
				.apply { it.lore(this) }
			it.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP)
			it.persistentDataContainer.set(SPAWNER_NAMESPACE, PersistentDataType.STRING, id)
		}
		return item
	}

	fun generateUninfusedSpawnerItem(name: String): ItemStack? {
		val config = configs[name] ?: return null
		val item = config.infusionSettings.getOrNull()?.item ?: return generateSpawnerItem(name, config)
		item.editMeta {
			it.persistentDataContainer.set(INFUSE_NAMESPACE, PersistentDataType.STRING, name)
		}
		return item
	}

	fun getSpawnerSettingsById(id: String): SpawnerConfig? = configs[id]

	fun reloadConfigs() {
		configs = spawnerConfigsManager.loadConfigs()
		spawners.forEach {
			it.settings = configs[it.id]!!
		}
	}

	fun updateSpawner(spawner: Spawner) {
		storage.removeSpawnerData(spawner.block.location)
		storage.addSpawnerData(SpawnerData(spawner.block.location, spawner.id, spawner.placedBy.uniqueId, spawner.stackAmount, spawner.enableHologram))
	}

	@EventHandler
	fun uninfusedPlaceEvent(event: BlockPlaceEvent) {
		val item = event.itemInHand
		if(!item.hasItemMeta()) return
		if(item.itemMeta.persistentDataContainer.has(INFUSE_NAMESPACE)) event.isCancelled = true
	}

	@EventHandler
	fun spawnerPlaceEvent(event: BlockPlaceEvent) {
		val item = event.itemInHand
		if(!item.hasItemMeta()) return
		if(!item.itemMeta.persistentDataContainer.has(SPAWNER_NAMESPACE)) return

		val type = item.itemMeta.persistentDataContainer.get(SPAWNER_NAMESPACE, PersistentDataType.STRING)!!
		val spawnerData = configs[type]!!
		val config = configs[type]!!

		val spawnerState = event.block.state as? CreatureSpawner ?: return
		val firstSpawnType = spawnerData.spawns.firstOrNull()
		when (firstSpawnType?.type) {
			SpawnerConfig.SpawnEntityType.MOB -> spawnerState.spawnedType = EntityType.valueOf(firstSpawnType.id)
			SpawnerConfig.SpawnEntityType.MYTHIC_MOB -> {
				val mob = MythicBukkit.inst().mobManager.getMythicMob(firstSpawnType.id).orElse(null)!!
				spawnerState.setSpawnedItem(mob.mythicEntity.head)
			}
			SpawnerConfig.SpawnEntityType.ECO_MOBS -> {
				val egg = EcoMobs.getByID(firstSpawnType.id)!!.spawnEgg
				if(egg != null) {
					spawnerState.setSpawnedItem(egg.item.item)
				} else {
					spawnerState.setSpawnedItem(config.headItem)
				}
			}
			SpawnerConfig.SpawnEntityType.ITEM -> spawnerState.setSpawnedItem(ItemStack(Material.valueOf(firstSpawnType.id)))
			SpawnerConfig.SpawnEntityType.ECO_ITEM -> spawnerState.setSpawnedItem(Items.lookup(firstSpawnType.id).item!!)
			SpawnerConfig.SpawnEntityType.ECO_ARMOR -> spawnerState.setSpawnedItem(ArmorSets.getByID(firstSpawnType.id)!!.getItemStack(ArmorSlot.CHESTPLATE))
			else -> {
				spawnerState.setSpawnedItem(config.headItem)
			}
		}
		spawnerState.update()

		val data = SpawnerData(event.block.location, type, event.player.uniqueId)
		storage.addSpawnerData(data)
		spawners.add(Spawner(type, config, event.block, event.player, true, 1))
	}

	@EventHandler
	fun blockBreakEvent(event: BlockBreakEvent) {
		handleSilkTouch(event)
		spawners
			.toList() // copy list
			.filter { it.block.location == event.block.location }
			.forEach {
				it.destroy()
				spawners.remove(it)
				storage.removeSpawnerData(it.block.location)
			}
	}

	private fun handleSilkTouch(event: BlockBreakEvent) {
		if(event.block.type != Material.SPAWNER) return

		val itemInHand = event.player.inventory.itemInMainHand // Cannot mine with off-hand
		if(!itemInHand.hasItemMeta()) return
		if(!itemInHand.itemMeta.enchants.keys.contains(Enchantment.SILK_TOUCH)) return
		if(!event.player.hasPermission("customspawners.silktouch")) return

		val spawner = spawners.firstOrNull { it.block.location == event.block.location }
		val itemToDrop = if(spawner != null) {
			generateSpawnerItem(spawner.id, spawner.settings)!!
		} else {
			val spawnerState = event.block.state as? CreatureSpawner
			if(spawnerState?.spawnedType == null) return

			generateSpawnerItem("vanilla-${spawnerState.spawnedType!!.name.lowercase()}", null)!!
		}

		event.isDropItems = false
		repeat(spawner?.stackAmount ?: 1) {
			event.block.location.world.dropItemNaturally(event.block.location, itemToDrop)
		}
	}

	@EventHandler
	fun interactWithBlockEvent(event: PlayerInteractEvent) {
		if(event.action != Action.RIGHT_CLICK_BLOCK) return
		if(event.player.isSneaking) return
		val block = event.clickedBlock ?: return
		val spawner = spawners.firstOrNull { it.block.location == block.location } ?: return

		val item = event.player.inventory.itemInMainHand

		if(item.itemMeta?.persistentDataContainer?.has(SPAWNER_NAMESPACE) == true) { // Custom spawner
			if(item.type.name.contains("SPAWN_EGG")) { // Prevent changing spawner type
				event.isCancelled = true
				return
			}

			val type = item.itemMeta.persistentDataContainer.get(SPAWNER_NAMESPACE, PersistentDataType.STRING)!!

			if(type == spawner.id) {
				if(!spawner.settings.stackable) return
				if(spawner.stackAmount >= spawner.settings.maxStack) return
				event.isCancelled = true

				if(item.amount > 1) {
					item.amount--
				} else {
					event.player.inventory.setItemInMainHand(null)
				}
				spawner.stackAmount++
                updateSpawner(spawner)
				event.player.sendMessage(messages.spawnerStacked
					.placeholder("spawner", spawner.id)
					.placeholder("stacked_amount", spawner.stackAmount)
					.placeholderAPI(event.player)
				)
			}
			return
		}

		event.isCancelled = true
        Bukkit.getScheduler().runTask(plugin, Runnable {
            val menu = SpawnerMenu(spawner, this, boosterManager, messages)
            menu.show(event.player)
        })
	}

	@EventHandler
	fun spawnerSpawnEvent(event: SpawnerSpawnEvent) {
		if(spawners.none { it.block.location == event.spawner?.location }) return
		event.isCancelled = true
	}
}