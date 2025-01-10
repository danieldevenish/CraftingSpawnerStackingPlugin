package wtf.nucker.customspawners.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wtf.nucker.customspawners.booster.Booster
import wtf.nucker.customspawners.spawners.Spawner
import wtf.nucker.customspawners.spawners.SpawnerManager
import wtf.nucker.customspawners.util.InventoryFrameworkKt.addSingleItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.backgroundPane
import wtf.nucker.customspawners.util.InventoryFrameworkKt.getIndex
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toGuiItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toHolder
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class SpawnerMenu(private val spawner: Spawner, private val spawnerManager: SpawnerManager)
	: ChestGui(6, Component.text("${spawner.id} spawner").toHolder()) {

	private companion object {
		val HEAD_ITEM_SLOT = Slot.fromXY(4, 1)
		val QUANTITY_ITEM_SLOT = Slot.fromXY(4, 3)
		val SPAWN_RATE_SLOT = Slot.fromXY(4, 5)
		val HOLOGRAM_TOGGLE_SLOT = Slot.fromXY(2, 2)
		val BOOSTER_SLOT = Slot.fromXY(6, 2)
	}

	private val settings = spawner.settings

//	private var hologramToggled = true

	init {
		backgroundPane(ItemStack(Material.BLACK_STAINED_GLASS_PANE).toGuiItem(), false) {
			if(it.currentItem?.type == Material.BLACK_STAINED_GLASS_PANE) it.isCancelled = true
		}

		val headItem = settings.headItem
		addSingleItem(headItem.toGuiItem(), HEAD_ITEM_SLOT)

		val hologramToggleItem = ItemStack(Material.ENDER_EYE)
		hologramToggleItem.editMeta {
			it.itemName(Component.text("Toggle Hologram", NamedTextColor.DARK_AQUA))
			it.lore(listOf(
				Component.text("Click here to toggle the hologram of the spawner", NamedTextColor.GRAY)
			))
		}
		addSingleItem(hologramToggleItem.toGuiItem {
			spawner.enableHologram = !spawner.enableHologram
			spawnerManager.updateSpawner(spawner)
			if(spawner.enableHologram) {
				it.whoClicked.sendMessage(Component.text("Hologram enabled", NamedTextColor.GREEN))
			} else {
				it.whoClicked.sendMessage(Component.text("Hologram disabled", NamedTextColor.RED))
			}
		}, HOLOGRAM_TOGGLE_SLOT)

		val boosterItem = ItemStack(Material.EMERALD)
		addSingleItem(boosterItem.toGuiItem(), BOOSTER_SLOT) {
			val item = it.cursor
			if(item.itemMeta?.persistentDataContainer?.has(Booster.BOOSTER_NAMESPACE) != true) return@addSingleItem

			if(item.amount > 1) {
				item.amount--
			} else {
				it.setCursor(null)
			}
			it.whoClicked.sendMessage(Component.text("Booster applied", NamedTextColor.GREEN))
		}

		val quantityItem = ItemStack(Material.PAPER)
		quantityItem.editMeta {
			it.itemName(Component.text("Quantity: ${settings.spawnQuantity}", NamedTextColor.LIGHT_PURPLE))
			it.lore(
				settings.spawns
					.map { spawner ->
						(if(spawner.group != "") settings.groupChances[spawner.group]!! else spawner.chance) to spawner
					}
					.map { spawn ->
						Component.text("${spawn.second.id} (${spawn.second.type}) - ${spawn.first}", NamedTextColor.DARK_GREEN)
							.decoration(TextDecoration.ITALIC, false)
					}
			)
		}
		addSingleItem(quantityItem.toGuiItem(), QUANTITY_ITEM_SLOT)

		val spawnRateItem = ItemStack(Material.CLOCK)
		spawnRateItem.editMeta {
			it.itemName(Component.text("Spawn Rate", NamedTextColor.LIGHT_PURPLE))
		}
		addSingleItem(spawnRateItem.toGuiItem(), SPAWN_RATE_SLOT)

		val runnable = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			val item = inventory.getItem(SPAWN_RATE_SLOT.getIndex(1))!!
			val newTime = ((spawner.lastTrigger + settings.spawnRate.seconds.inWholeMilliseconds) - System.currentTimeMillis()).milliseconds.inWholeSeconds
			item.editMeta {
				it.lore(listOf(
					Component.text("Spawn Rate: ${settings.spawnRate}").decoration(TextDecoration.ITALIC, false),
					Component.text("Next Spawn: $newTime").decoration(TextDecoration.ITALIC, false),
					Component.text("Stacking: x${spawner.stackAmount}").decoration(TextDecoration.ITALIC, false)
				))
			}
			inventory.setItem(SPAWN_RATE_SLOT.getIndex(1), item)
		}, 0L, 20L)
		setOnClose {
			runnable.cancel()
		}
	}
}