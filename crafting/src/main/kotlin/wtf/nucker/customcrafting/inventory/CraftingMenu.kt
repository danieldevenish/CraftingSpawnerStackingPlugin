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
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import wtf.nucker.core.InventoryFrameworkKt.addSingleItem
import wtf.nucker.core.InventoryFrameworkKt.backgroundPane
import wtf.nucker.core.InventoryFrameworkKt.getIndex
import wtf.nucker.core.InventoryFrameworkKt.toGuiItem
import wtf.nucker.core.InventoryFrameworkKt.toHolder
import wtf.nucker.customcrafting.data.PlayerData
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.recipe.CustomRecipe
import wtf.nucker.customcrafting.recipe.MatchItem
import wtf.nucker.customcrafting.recipe.RecipeManager
import java.util.*
import kotlin.math.floor

class CraftingMenu(
	private val recipeManager: RecipeManager,
	private val storage: DataStorage,
	private val previewRecipe: CustomRecipe? = null,
	previewData: Pair<PlayerData, UUID>? = null
) : ChestGui(6, Component.text(if(previewRecipe == null) "Crafting" else "Previewing ${previewRecipe.result.type.name}", NamedTextColor.BLACK).toHolder()) {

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

	private val isPreview: Boolean
		get() = previewRecipe != null

	private var fuelPercent = 0
	private var crafting = false
	private var currentTool: ItemStack? = null

	private val percentPane: StaticPane = StaticPane(0, 1, 1, 4, Priority.HIGH)
	private val emptyItem: ItemStack = ItemStack(Material.WHITE_STAINED_GLASS_PANE)
	private val fullItem: ItemStack = ItemStack(Material.GREEN_STAINED_GLASS_PANE)

	private val timeItem: ItemStack = ItemStack(Material.CLOCK)

	init {
		if((previewRecipe == null) xor (previewData == null)) throw IllegalArgumentException("Given either recipe or data, but not both, can't preview.")

		backgroundPane(ItemStack(Material.BLACK_STAINED_GLASS_PANE).toGuiItem(), false) {
			if(it.currentItem?.type == Material.BLACK_STAINED_GLASS_PANE) it.isCancelled = true
		}

		val blankItem = ItemStack(Material.AIR)
		ENTRY_SLOTS.forEachIndexed { i, slot ->
			val item = if(isPreview) {
				(previewRecipe!!.shape.items.getOrNull(i)?.item ?: ItemStack(Material.AIR)).toGuiItem()
			} else blankItem.toGuiItem()
			addSingleItem(
				item,
				slot, priority = Priority.HIGHEST,
				cancelled = false
			) {
				if(crafting || isPreview) it.isCancelled = true
			}
		}
		if(isPreview) updateFuelPercent(previewData!!.first, previewData.second)
		addSingleItem(blankItem.toGuiItem(), OUTPUT_SLOT, cancelled = false) {
			if(inventory.getItem(OUTPUT_SLOT.getIndex(1))?.type in listOf(null, Material.AIR)) it.isCancelled = true
		}

		repeat(4) {
			percentPane.addItem(
				if(it + 1 <= fuelPercent) fullItem.toGuiItem() else emptyItem.toGuiItem(),
				Slot.fromIndex(it)
			)
		}
		percentPane.setOnClick { it.isCancelled = true }
		addPane(percentPane)

		val toolItem = ItemStack(Material.SMITHING_TABLE)
		addSingleItem(toolItem.toGuiItem(), TOOL_SLOT, cancelled = false) {
			if(currentTool == null) {
				currentTool = it.cursor.clone()
				it.currentItem = null
				return@addSingleItem
			}
			if(it.cursor.type != Material.AIR) {
				currentTool = it.cursor.clone()
				return@addSingleItem
			}
			it.isCancelled = true
			it.whoClicked.inventory.addItem(currentTool!!.clone())
			inventory.setItem(TOOL_SLOT.getIndex(1), toolItem)
			currentTool = null

		}

		val recipeItem = ItemStack(Material.BOOK)
		addSingleItem(recipeItem.toGuiItem(), RECIPE_SLOT) {
			RecipesMenu(recipeManager, storage).show(it.whoClicked)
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
			crafting = false
		}

		addSingleItem(timeItem.toGuiItem(), TIME_SLOT)
		val startItem: ItemStack = ItemStack(Material.GREEN_STAINED_GLASS_PANE).apply {
			editMeta {
				it.itemName(Component.text("Start", NamedTextColor.RED))
				Component.text("Start crafting process", NamedTextColor.GRAY)
			}
		}
		addSingleItem(startItem.toGuiItem(), START_SLOT, onClick = ::startCraft)

		setOnGlobalClick(::updateFuelPercent)
		setOnClose {
			it.inventory.getItem(OUTPUT_SLOT.getIndex(1))?.apply { it.player.inventory.addItem(this) }
			if(!isPreview) {
				ENTRY_SLOTS.forEach { slot ->
					it.inventory.getItem(slot.getIndex(1))?.apply { it.player.inventory.addItem(this) }
				}
				return@setOnClose
			}

			// Open normal crafting menu if in preview and player closes
			if(it.reason == InventoryCloseEvent.Reason.PLAYER) {
				it.player.closeInventory()
				Bukkit.getScheduler().runTaskLater(plugin, Runnable {
					RecipesMenu(recipeManager, storage).show(it.player)
				}, 1L)
			}
		}
	}

	private fun startCraft(event: InventoryClickEvent) {
		val input = ENTRY_SLOTS.map { inventory.getItem(it.getIndex(1)) ?: ItemStack(Material.AIR) }
		val recipe = recipeManager.processCraft(input, currentTool) ?: return
		val takenItems: MutableList<ItemStack> = mutableListOf()

		if(storage.retrievePlayerData(event.whoClicked.uniqueId).fuel < recipe.requiredFuel) {
			event.whoClicked.sendMessage(Component.text("You need more fuel", NamedTextColor.RED))
			return
		}

		if(isPreview) {
			val requiredItems = previewRecipe!!.shape.items.toMutableList()
			event.whoClicked.inventory.contents.forEachIndexed { i, item ->
				var toRemove: MatchItem? = null
				requiredItems.forEach loop@ {
					if(item?.type?.equals(it.item.type) == true) {
						toRemove = it
						takenItems.add(item)
						event.whoClicked.inventory.setItem(i, null)
						return@loop
					}
				}
				toRemove?.apply { requiredItems.remove(this) }
				toRemove = null
			}
			if(requiredItems.isNotEmpty()) {
				event.whoClicked.sendMessage(Component.text("You are missing some items", NamedTextColor.RED))
				return
			}
		}

		ENTRY_SLOTS.forEach {
			inventory.setItem(it.getIndex(1), null)
		}
		updateFuelPercent(event)

		var time: Int = recipe.requiredTime
		var task: BukkitTask? = null
		crafting = true

		task = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
			if(!crafting) {
				// Cancel crafting
				ENTRY_SLOTS.forEachIndexed { i, slot ->
					inventory.setItem(slot.getIndex(1), input[i])
				}
				inventory.setItem(TIME_SLOT.getIndex(1), timeItem.apply {
					editMeta { it.lore(emptyList()) }
				})
				event.whoClicked.inventory.addItem(*takenItems.toTypedArray())
				updateFuelPercent(event)
				task?.cancel()
				return@Runnable
			}
			if(time <= 0) {
				inventory.setItem(TIME_SLOT.getIndex(1), timeItem.apply {
					editMeta { it.lore(emptyList()) }
				})
				inventory.setItem(OUTPUT_SLOT.getIndex(1), recipe.result)
				crafting = false

				val data = storage.retrievePlayerData(event.whoClicked.uniqueId)
				data.timeRemaining = null
				storage.updatePlayerData(event.whoClicked.uniqueId, data)

				task?.cancel()
				return@Runnable
			}
			val data = storage.retrievePlayerData(event.whoClicked.uniqueId)
			data.timeRemaining = time
			storage.updatePlayerData(event.whoClicked.uniqueId, data)

			inventory.setItem(TIME_SLOT.getIndex(1), timeItem.apply {
				editMeta { it.lore(listOf(Component.text("Crafting with ${time}s remaing", NamedTextColor.YELLOW))) }
			})

			time--
		}, 0L, 20L)
	}

	private fun updateFuelPercent(event: InventoryClickEvent) =
		updateFuelPercent(storage.retrievePlayerData(event.whoClicked.uniqueId), event.whoClicked.uniqueId)

	private fun updateFuelPercent(playerData: PlayerData, uuid: UUID) {
		Bukkit.getScheduler().runTask(plugin, Runnable {
			val input = ENTRY_SLOTS.map { inventory.getItem(it.getIndex(1)) ?: ItemStack(Material.AIR) }
			val recipe = recipeManager.processCraft(input, currentTool)

			if(recipe != null) {
				val cost = recipe.requiredFuel
				fuelPercent = floor((playerData.fuel.toDouble() / cost.toDouble()).coerceAtMost(1.0) * 4.0).toInt()
				playerData.currentRequiredFuel = cost
			} else {
				fuelPercent = 0
				playerData.currentRequiredFuel = null
			}
			storage.updatePlayerData(uuid, playerData)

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