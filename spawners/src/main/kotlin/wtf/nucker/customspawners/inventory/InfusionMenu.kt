package wtf.nucker.customspawners.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.Pane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wtf.nucker.customspawners.util.InventoryFrameworkKt.addSingleItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.backgroundPane
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toGuiItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toHolder

class InfusionMenu : ChestGui(6, Component.text("Infusion").toHolder()) {

	private companion object {
		val UNINFUSED_ITEM_SLOT = Slot.fromXY(4, 2)
		val INFUSED_ITEM_SLOT = Slot.fromXY(6, 2)

		val CANCEL_SLOT = Slot.fromXY(3, 5)
		val TIME_SLOT = Slot.fromXY(4, 5)
		val START_SLOT = Slot.fromXY(5, 5)
	}

	private val processingTime = 0

	init {
		backgroundPane(ItemStack(Material.BLACK_STAINED_GLASS_PANE).toGuiItem(), false) {
			if(it.currentItem?.type == Material.BLACK_STAINED_GLASS_PANE) it.isCancelled = true
		}

		val cancelItem = ItemStack(Material.RED_STAINED_GLASS_PANE)
		cancelItem.editMeta {
			it.itemName(Component.text("Cancel", NamedTextColor.RED))
			it.lore(listOf(
				Component.text("Cancel infusion process", NamedTextColor.GRAY)
			))
		}
		addSingleItem(cancelItem.toGuiItem(), CANCEL_SLOT) {
			it.whoClicked.sendMessage(Component.text("You cancelled"))
		}

		val timeItem = ItemStack(Material.CLOCK)
		timeItem.editMeta {
			it.itemName(Component.text("$processingTime seconds left", NamedTextColor.BLUE))
		}
		addSingleItem(timeItem.toGuiItem(), TIME_SLOT)

		val startItem = ItemStack(Material.GREEN_STAINED_GLASS_PANE)
		startItem.editMeta {
			it.itemName(Component.text("Start", NamedTextColor.RED))
			Component.text("Start infusion process", NamedTextColor.GRAY)
		}
		addSingleItem(startItem.toGuiItem(), START_SLOT) {
			it.whoClicked.sendMessage(Component.text("You started"))
		}

		val blankItem = ItemStack(Material.AIR)
		addSingleItem(blankItem.toGuiItem(), UNINFUSED_ITEM_SLOT, priority = Pane.Priority.HIGHEST , cancelled = false)
		addSingleItem(blankItem.toGuiItem(), INFUSED_ITEM_SLOT, cancelled = false)
	}
}