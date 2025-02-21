package wtf.nucker.customcrafting.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.OutlinePane
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane
import com.github.stefvanschie.inventoryframework.pane.Pane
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
import wtf.nucker.customcrafting.config.MessagesConfig
import wtf.nucker.customcrafting.config.SettingsConfig
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.recipe.RecipeManager

class RecipesMenu(
	private val recipeManager: RecipeManager,
	private val storage: DataStorage,
	private val menuConfig: SettingsConfig.MenusConfig,
	private val messages: MessagesConfig
	) : ChestGui(6, menuConfig.recipeMenu.title.toHolder()) {

		companion object {
			val NEXT_PAGE_SLOT: Slot = Slot.fromXY(3, 5)
			val PREVIOUS_PAGE_SLOT: Slot = Slot.fromXY(5, 5)
		}

	private val config = menuConfig.recipeMenu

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
					menuConfig,
					messages,
					it,
					storage.retrievePlayerData(event.whoClicked.uniqueId) to event.whoClicked.uniqueId
				).show(event.whoClicked)
			}
		}

		val paginatedPane = PaginatedPane(0, 0, 9, 5)
		paginatedPane.populateWithGuiItems(recipes)
		addPane(paginatedPane)

		addSingleItem(config.nextPageItem.toGuiItem {
			if(paginatedPane.page == paginatedPane.pages - 1) return@toGuiItem
			paginatedPane.page++
			update()
		}, NEXT_PAGE_SLOT)
		addSingleItem(config.previousPageItem.toGuiItem {
			if(paginatedPane.page == 0) return@toGuiItem
			paginatedPane.page--
			update()
		}, PREVIOUS_PAGE_SLOT)

		val backgroundPane = OutlinePane(0, 5, 9, 1, Pane.Priority.LOWEST)
		backgroundPane.addItem(config.backgroundItem.toGuiItem())
		backgroundPane.setRepeat(true)
		backgroundPane.setOnClick {
			if(it.currentItem?.isSimilar(config.backgroundItem) == true) {
				it.isCancelled = true
			}
		}
		addPane(backgroundPane)

		setOnClose {
			if(it.reason == InventoryCloseEvent.Reason.PLAYER) {
				it.player.closeInventory()
				Bukkit.getScheduler().runTaskLater(plugin, Runnable {
					CraftingMenu(recipeManager, storage, menuConfig, messages).show(it.player)
				}, 1L)
			}
		}
	}
}