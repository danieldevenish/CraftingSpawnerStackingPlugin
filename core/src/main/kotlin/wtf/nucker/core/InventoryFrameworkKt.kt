package wtf.nucker.core

import com.github.stefvanschie.inventoryframework.adventuresupport.ComponentHolder
import com.github.stefvanschie.inventoryframework.gui.GuiItem
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.OutlinePane
import com.github.stefvanschie.inventoryframework.pane.Pane
import com.github.stefvanschie.inventoryframework.pane.StaticPane
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack
import java.util.function.Consumer

object InventoryFrameworkKt {

	fun Component.toHolder(): ComponentHolder = ComponentHolder.of(this)

	fun ItemStack.toGuiItem(): GuiItem = GuiItem(this)

	fun ItemStack.toGuiItem(action: Consumer<InventoryClickEvent>): GuiItem = GuiItem(this, action)

	fun ChestGui.backgroundPane(item: GuiItem, cancelled: Boolean = true, onClick: (InventoryClickEvent) -> Unit = {}) {
		val backgroundPane = OutlinePane(0, 0, 9, this.rows, Pane.Priority.LOWEST)
		backgroundPane.addItem(item)
		backgroundPane.setRepeat(true)
		backgroundPane.setOnClick {
			if(it.currentItem?.isSimilar(item.item) == true) {
				it.isCancelled = cancelled
				onClick(it)
			}
		}
		addPane(backgroundPane)
	}

	fun ChestGui.addSingleItem(
		item: GuiItem, slot: Slot,
		priority: Pane.Priority = Pane.Priority.NORMAL,
		cancelled: Boolean = true,
		onClick: (InventoryClickEvent) -> Unit = {}
	) {
		val pane = StaticPane(slot, 1, 1, priority)
		pane.addItem(item, 0, 0)
		pane.setOnClick {
			it.isCancelled = cancelled
			onClick(it)
		}
		addPane(pane)
	}

	fun Slot.getIndex(length: Int) = (9 * getY(length)) + getX(length)
}