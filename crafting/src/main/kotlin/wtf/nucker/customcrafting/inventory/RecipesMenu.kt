package wtf.nucker.customcrafting.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.OutlinePane
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane
import com.github.stefvanschie.inventoryframework.pane.Pane
import com.github.stefvanschie.inventoryframework.pane.StaticPane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.ItemStack
import wtf.nucker.core.InventoryFrameworkKt.addSingleItem
import wtf.nucker.core.InventoryFrameworkKt.toGuiItem
import wtf.nucker.core.InventoryFrameworkKt.toHolder
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.recipe.RecipeManager

class RecipesMenu(
	private val recipeManager: RecipeManager,
	private val storage: DataStorage
	) : ChestGui(6, Component.text("Custom Recipes").toHolder()) {

	init {
		val recipes = recipeManager.registeredRecipes.map {
			ItemStack(Material.BOOK).apply {
				editMeta { meta ->
					meta.itemName(Component.text(it.result.type.name, NamedTextColor.DARK_GREEN))
					meta.lore(listOf(
						Component.empty(),
						Component.text("Craft creates ${it.result.type.name}", NamedTextColor.GRAY),
						Component.text("It costs ${it.requiredFuel} fuel", NamedTextColor.GRAY)
					))
				}
			}.toGuiItem { event ->
				event.isCancelled = true
				CraftingMenu(
					recipeManager,
					storage,
					it,
					storage.retrievePlayerData(event.whoClicked.uniqueId) to event.whoClicked.uniqueId
				).show(event.whoClicked)
			}
		}

		val paginatedPane = PaginatedPane(0, 0, 9, 5)

		paginatedPane.populateWithGuiItems(recipes)
		addPane(paginatedPane)

		val controlsPane = StaticPane(Slot.fromXY(0, 5), 9, 1)
		// Add navigation buttons
		val nextPageItem = ItemStack(Material.ARROW).apply {
			editMeta { it.itemName(Component.text("Next Page", NamedTextColor.GREEN)) }
		}.toGuiItem {
			if(paginatedPane.page == paginatedPane.pages - 1) return@toGuiItem
			paginatedPane.page++
			update()
		}

		val previousPageItem = ItemStack(Material.ARROW).apply {
			editMeta { it.itemName(Component.text("Previous Page", NamedTextColor.RED)) }
		}.toGuiItem {
			if(paginatedPane.page == 0) return@toGuiItem
			paginatedPane.page--
			update()
		}

		val backgroundPane = OutlinePane(0, 5, 9, 1, Pane.Priority.LOWEST)
		val bgItem = ItemStack(Material.BLACK_STAINED_GLASS_PANE)
		backgroundPane.addItem(bgItem.toGuiItem())
		backgroundPane.setRepeat(true)
		backgroundPane.setOnClick {
			if(it.currentItem?.isSimilar(bgItem) == true) {
				it.isCancelled = true
			}
		}
		addPane(backgroundPane)
		addSingleItem(previousPageItem, Slot.fromXY(3, 5))
		addSingleItem(nextPageItem, Slot.fromXY(5, 5))

		setOnClose {
			if(it.reason == InventoryCloseEvent.Reason.PLAYER) {
				it.player.closeInventory()
				Bukkit.getScheduler().runTaskLater(plugin, Runnable {
					CraftingMenu(recipeManager, storage).show(it.player)
				}, 1L)
			}
		}
	}
}