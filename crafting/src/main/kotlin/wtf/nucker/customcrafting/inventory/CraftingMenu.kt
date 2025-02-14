package wtf.nucker.customcrafting.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.Pane.Priority
import com.github.stefvanschie.inventoryframework.pane.StaticPane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack
import wtf.nucker.core.InventoryFrameworkKt.addSingleItem
import wtf.nucker.core.InventoryFrameworkKt.backgroundPane
import wtf.nucker.core.InventoryFrameworkKt.getIndex
import wtf.nucker.core.InventoryFrameworkKt.toGuiItem
import wtf.nucker.core.InventoryFrameworkKt.toHolder
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.recipe.RecipeManager
import kotlin.math.floor

class CraftingMenu(
	private val recipeManager: RecipeManager,
	private val storage: DataStorage
) : ChestGui(6, Component.text("Crafting", NamedTextColor.BLACK).toHolder()) {

	private companion object {
		val OUTPUT_SLOT = Slot.fromXY(7, 2)
		const val ENTRY_LENGTH = 3
		const val ENTRY_HEIGHT = 3
		val ENTRY_SLOTS = List(ENTRY_LENGTH * ENTRY_HEIGHT) {
			Slot.fromXY(3 + (it % ENTRY_LENGTH), 1 + (it / ENTRY_LENGTH))
		}

		val TOOL_SLOT = Slot.fromXY(2, 2)
		val RECIPE_SLOT = Slot.fromXY(7, 5)


		val CANCEL_SLOT = Slot.fromXY(3, 5)
		val TIME_SLOT = Slot.fromXY(4, 5)
		val START_SLOT = Slot.fromXY(5, 5)
	}

	private var fuelPercent = 0
	private var crafting = false

	init {
		backgroundPane(ItemStack(Material.BLACK_STAINED_GLASS_PANE).toGuiItem(), false) {
			if(it.currentItem?.type == Material.BLACK_STAINED_GLASS_PANE) it.isCancelled = true
		}

		val blankItem = ItemStack(Material.AIR)
		ENTRY_SLOTS.forEach {
			addSingleItem(blankItem.toGuiItem(), it, priority = Priority.HIGHEST)
		}
		addSingleItem(blankItem.toGuiItem(), OUTPUT_SLOT) {
			if(inventory.getItem(OUTPUT_SLOT.getIndex(1))?.type in listOf(null, Material.AIR)) it.isCancelled = false
		}

		val percentPane = StaticPane(0, 1, 1, 4, Priority.HIGH)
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

		val toolItem = ItemStack(Material.SMITHING_TABLE)
		addSingleItem(toolItem.toGuiItem(), TOOL_SLOT) {
			// TODO: tool feature
		}

		val recipeItem = ItemStack(Material.BOOK)
		addSingleItem(recipeItem.toGuiItem(), RECIPE_SLOT) {
			// TODO: Link with recipe menu
		}

		val cancelItem: ItemStack = ItemStack(Material.RED_STAINED_GLASS_PANE).apply {
			editMeta {
				it.itemName(Component.text("Cancel", NamedTextColor.RED))
				it.lore(listOf(
					Component.text("Cancel crafting process", NamedTextColor.GRAY)
				))
			}
		}
		addSingleItem(cancelItem.toGuiItem(), CANCEL_SLOT) {
			// TODO: functionality
		}

		val timeItem: ItemStack = ItemStack(Material.CLOCK)
		addSingleItem(timeItem.toGuiItem(), TIME_SLOT) {
			// TODO: functionality
		}

		val startItem: ItemStack = ItemStack(Material.GREEN_STAINED_GLASS_PANE).apply {
			editMeta {
				it.itemName(Component.text("Start", NamedTextColor.RED))
				Component.text("Start crafting process", NamedTextColor.GRAY)
			}
		}
		addSingleItem(startItem.toGuiItem(), START_SLOT) {
			val input = ENTRY_SLOTS.map { inventory.getItem(it.getIndex(1)) ?: ItemStack(Material.AIR) }
			val recipe = recipeManager.processCraft(input) ?: return@addSingleItem
			ENTRY_SLOTS.forEach {
				inventory.setItem(it.getIndex(1), null)
			}
			inventory.setItem(OUTPUT_SLOT.getIndex(1), recipe.result)
		}

		setOnGlobalClick {
			Bukkit.getScheduler().runTask(Bukkit.getPluginManager().plugins.first(), Runnable {
				val newCalculation = calculateFuelPercent(it)
				if(newCalculation == fuelPercent) return@Runnable
				fuelPercent = newCalculation

				repeat(4) { i ->
					inventory.setItem(Slot.fromXY(0, 4 - i).getIndex(1), if(i + 1 <= fuelPercent) fullItem else emptyItem)
				}
				repeat(4) {
					percentPane.addItem(
						if(it + 1 <= fuelPercent) fullItem.toGuiItem() else emptyItem.toGuiItem(),
						Slot.fromIndex(it)
					)
				}
			})
		}
	}

	private fun calculateFuelPercent(event: InventoryClickEvent): Int {
		val input = ENTRY_SLOTS.map { inventory.getItem(it.getIndex(1)) ?: ItemStack(Material.AIR) }
		val recipe = recipeManager.processCraft(input) ?: return 0

		val cost = recipe.requiredFuel
		val playerData = storage.retrievePlayerData(event.whoClicked.uniqueId)

		return floor((playerData.fuel.toDouble() / cost.toDouble()).coerceAtMost(1.0) * 4.0).toInt()
	}
}