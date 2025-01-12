package wtf.nucker.customspawners.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.Pane.Priority
import com.github.stefvanschie.inventoryframework.pane.StaticPane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.spawners.SpawnerManager
import wtf.nucker.customspawners.spawners.SpawnerManager.Companion.INFUSE_NAMESPACE
import wtf.nucker.customspawners.util.ComponentsKt.placeholder
import wtf.nucker.customspawners.util.InventoryFrameworkKt.addSingleItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.backgroundPane
import wtf.nucker.customspawners.util.InventoryFrameworkKt.getIndex
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toGuiItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toHolder
import kotlin.jvm.optionals.getOrNull
import kotlin.math.floor

class InfusionMenu(private val spawnerManager: SpawnerManager, private val storage: DataStorage, private val messages: MessagesConfig)
	: ChestGui(6, Component.text("Infusion").toHolder()) {

	private companion object {
		val UNINFUSED_ITEM_SLOT = Slot.fromXY(4, 2)
		val INFUSED_ITEM_SLOT = Slot.fromXY(6, 2)

		val CANCEL_SLOT = Slot.fromXY(3, 5)
		val TIME_SLOT = Slot.fromXY(4, 5)
		val START_SLOT = Slot.fromXY(5, 5)
	}

//	private val processingTime = 0 TODO
	private var fuelPercent = 0

	init {
		backgroundPane(ItemStack(Material.BLACK_STAINED_GLASS_PANE).toGuiItem(), false) {
			if(it.currentItem?.type == Material.BLACK_STAINED_GLASS_PANE) it.isCancelled = true
		}

		val percentPane = StaticPane(1, 1, 1, 4, Priority.HIGH)
		val emptyItem = ItemStack(Material.WHITE_STAINED_GLASS_PANE)
		val fullItem = ItemStack(Material.GREEN_STAINED_GLASS_PANE)
		repeat(4) {
			percentPane.addItem(
				if(it + 1 <= fuelPercent) fullItem.toGuiItem() else emptyItem.toGuiItem(),
				Slot.fromIndex(it)
			)
		}
		percentPane.setOnClick { it.isCancelled = true }
		addPane(percentPane)

		val cancelItem = ItemStack(Material.RED_STAINED_GLASS_PANE)
		cancelItem.editMeta {
			it.itemName(Component.text("Cancel", NamedTextColor.RED))
			it.lore(listOf(
				Component.text("Cancel infusion process", NamedTextColor.GRAY)
			))
		}
		addSingleItem(cancelItem.toGuiItem(), CANCEL_SLOT) {
			// TODO: functionality
		}

		val timeItem = ItemStack(Material.CLOCK)
		addSingleItem(timeItem.toGuiItem(), TIME_SLOT)

		val startItem = ItemStack(Material.GREEN_STAINED_GLASS_PANE)
		startItem.editMeta {
			it.itemName(Component.text("Start", NamedTextColor.RED))
			Component.text("Start infusion process", NamedTextColor.GRAY)
		}
		addSingleItem(startItem.toGuiItem(), START_SLOT, onClick = ::onFusionStart)

		val blankItem = ItemStack(Material.AIR)
		addSingleItem(blankItem.toGuiItem(), UNINFUSED_ITEM_SLOT, priority = Priority.HIGHEST , cancelled = false)
		addSingleItem(blankItem.toGuiItem(), INFUSED_ITEM_SLOT, cancelled = false)

		setOnGlobalClick {
			Bukkit.getScheduler().runTask(Bukkit.getPluginManager().plugins.first(), Runnable {
				val newCalculation = calculateFuelPercent(it)
				if(newCalculation == fuelPercent) return@Runnable
				fuelPercent = newCalculation

				repeat(4) { i ->
					inventory.setItem(Slot.fromXY(1, 4 - i).getIndex(1), if(i + 1 <= fuelPercent) fullItem else emptyItem)
				}
			})
		}

		setOnClose {
			val uninfusedItem = getItemInUninfusedSlot(it.inventory)
			val infusedItem = getItemInInfusedSlot(it.inventory)

			if(uninfusedItem != null) {
				it.inventory.remove(uninfusedItem)
				it.player.inventory.addItem(uninfusedItem)
			}
			if(infusedItem != null) {
				it.inventory.remove(infusedItem)
				it.player.inventory.addItem(infusedItem)
			}
		}
	}

	private fun getItemInUninfusedSlot(inventory: Inventory): ItemStack? = inventory.getItem(UNINFUSED_ITEM_SLOT.getIndex(1))
	private fun getItemInInfusedSlot(inventory: Inventory): ItemStack? = inventory.getItem(INFUSED_ITEM_SLOT.getIndex(1))

	private fun onFusionStart(event: InventoryClickEvent) {
		val player = event.whoClicked as? Player ?: return
		val uninfusedItem = getItemInUninfusedSlot(event.inventory)

		if(uninfusedItem == null) {
			player.sendMessage(messages.noItemToInfuse)
			return
		}
		if(!uninfusedItem.hasItemMeta() || !uninfusedItem.itemMeta.persistentDataContainer.has(INFUSE_NAMESPACE)) {
			player.sendMessage(messages.notUninfusedItem)
			return
		}

		val id = uninfusedItem.itemMeta.persistentDataContainer.get(INFUSE_NAMESPACE, PersistentDataType.STRING)!!
		val spawner = spawnerManager.getSpawnerSettingsById(id)!!

		val cost = spawner.infusionSettings.get().cost
		val playerData = storage.retrievePlayerData(player)
		if(playerData.fuel < cost) {
			player.sendMessage(messages.missingFuel.placeholder("missing_fuel", cost - playerData.fuel))
			return
		}


		val generatedSpawner = spawnerManager.generateSpawnerItem(id)!!
		playerData.fuel -= cost
		storage.updatePlayerData(player.uniqueId, playerData)
		if(uninfusedItem.amount == 1) event.inventory.remove(uninfusedItem) else uninfusedItem.amount--
		getItemInInfusedSlot(event.inventory)?.let { event.whoClicked.inventory.addItem(it) }
		event.inventory.setItem(INFUSED_ITEM_SLOT.getIndex(1), generatedSpawner)
		player.sendMessage(messages.successfullyInfused.placeholder("spawner", id))
	}

	private fun calculateFuelPercent(event: InventoryClickEvent): Int {
		val uninfusedItem = getItemInUninfusedSlot(event.inventory) ?: return 0
		if(uninfusedItem.itemMeta?.persistentDataContainer?.has(INFUSE_NAMESPACE) != true) return 0

		val id = uninfusedItem.itemMeta.persistentDataContainer.get(INFUSE_NAMESPACE, PersistentDataType.STRING) ?: return 0
		val spawner = spawnerManager.getSpawnerSettingsById(id) ?: return 0

		val cost = spawner.infusionSettings.getOrNull()?.cost ?: return 4 // No cost, therefore has 100% of the fuel
		val playerData = storage.retrievePlayerData(event.whoClicked.uniqueId)

		return floor((playerData.fuel.toDouble() / cost.toDouble()).coerceAtMost(1.0) * 4.0).toInt()
	}
}