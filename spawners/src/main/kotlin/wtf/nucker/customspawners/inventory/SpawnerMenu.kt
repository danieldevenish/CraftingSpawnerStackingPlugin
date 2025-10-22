package wtf.nucker.customspawners.inventory

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui
import com.github.stefvanschie.inventoryframework.pane.util.Slot
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wtf.nucker.core.ComponentsKt.placeholder
import wtf.nucker.core.ComponentsKt.itemPlaceholder
import wtf.nucker.core.ComponentsKt.placeholderAPI
import wtf.nucker.core.InventoryFrameworkKt.addSingleItem
import wtf.nucker.core.InventoryFrameworkKt.backgroundPane
import wtf.nucker.core.InventoryFrameworkKt.getIndex
import wtf.nucker.core.InventoryFrameworkKt.toGuiItem
import wtf.nucker.core.InventoryFrameworkKt.toHolder
import wtf.nucker.customspawners.booster.Booster
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.spawners.Spawner
import wtf.nucker.customspawners.spawners.SpawnerManager
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/* TODO:
- items not updating
- hologram item doesnt cancel clicks after being changed
- some placeholders aren't working
 */

class SpawnerMenu(
	private val spawner: Spawner,
	private val spawnerManager: SpawnerManager,
	private val boosterManager: BoosterManager,
	private val messages: MessagesConfig
) : ChestGui(
    6,
    spawner.settings.menuTitle
        .placeholder("spawner_stacking", spawner.stackAmount)
        .placeholder("spawn_quantity", spawner.spawnAmount)
        .toHolder()
) {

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
            .clone()
            .itemPlaceholder("spawner_stacking", spawner.stackAmount)
            .itemPlaceholder("spawn_quantity", spawner.spawnAmount)
        headItem.lore?.forEach { println(it) }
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
			val id = item.itemMeta!!.persistentDataContainer.get(Booster.BOOSTER_NAMESPACE, PersistentDataType.STRING)!!

			if(spawner.booster != null && (System.currentTimeMillis() - spawner.boosterSet).milliseconds.inWholeSeconds < spawner.booster!!.duration) {
				it.whoClicked.sendMessage(messages.boosterAlreadyActive.placeholder("booster", id).placeholderAPI(it.whoClicked))
				return@addSingleItem
			}
			// Booster either doesn't exist or has expired
			val booster = boosterManager.getBooster(id) ?: throw NullPointerException("Unable to find booster by id of $id")

			spawner.booster = booster
			if(item.amount > 1) {
				item.amount--
			} else {
				it.setCursor(null)
			}
			it.whoClicked.sendMessage(messages.boosterApplied.placeholder("booster", id).placeholderAPI(it.whoClicked))
		}

		val quantityItem = spawner.settings.quantityItem
            .clone()
            .itemPlaceholder("spawn_quantity", spawner.spawnAmount)
            .itemPlaceholder("spawner_stacking", spawner.stackAmount)
		addSingleItem(quantityItem.toGuiItem(), QUANTITY_ITEM_SLOT)

		val spawnRateItem = ItemStack(Material.CLOCK)
		spawnRateItem.editMeta {
			it.itemName(Component.text("Spawn Rate", NamedTextColor.LIGHT_PURPLE))
		}
		addSingleItem(spawnRateItem.toGuiItem(), SPAWN_RATE_SLOT)

		val runnable = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			val quantityItem = inventory.getItem(QUANTITY_ITEM_SLOT.getIndex(1))!!
			quantityItem.amount = settings.spawnQuantity

			val spawnItem = inventory.getItem(SPAWN_RATE_SLOT.getIndex(1))!!
			val newSpawnTime = ((spawner.lastTrigger + (settings.spawnRate.seconds.inWholeMilliseconds / (spawner.booster?.rateModifier ?: 1.0))) - System.currentTimeMillis()).milliseconds.inWholeSeconds
			spawnItem.editMeta {
				it.lore(listOf(
					Component.text("Spawn Rate: ${settings.spawnRate / (spawner.booster?.rateModifier ?: 1.0)}")
						.decoration(TextDecoration.ITALIC, false),
					Component.text("Next Spawn: $newSpawnTime").decoration(TextDecoration.ITALIC, false),
					Component.text("Stacking: x${spawner.stackAmount}").decoration(TextDecoration.ITALIC, false)
				))
			}

			val boosterSlotItem = inventory.getItem(BOOSTER_SLOT.getIndex(1))!!
			boosterSlotItem.editMeta {
				val booster = spawner.booster
				it.itemName(Component.text("Current Booster: ${spawner.booster?.id ?: "None active"}", NamedTextColor.LIGHT_PURPLE))
				val runDuration = (System.currentTimeMillis() - spawner.boosterSet).milliseconds.inWholeSeconds
				if(booster != null && runDuration < booster.duration) {
					it.lore(listOf(
						Component.empty(),
						Component.text("Current Booster: ${booster.id}").decoration(TextDecoration.ITALIC, false),
						Component.text("Expires in: ${booster.duration - runDuration}s")
							.decoration(TextDecoration.ITALIC, false),
						Component.text("Rate Modifier: ${booster.rateModifier * 100}%").decoration(TextDecoration.ITALIC, false),
						Component.text("Quantity Modifier: ${booster.quantityModifier * 100}%").decoration(TextDecoration.ITALIC, false),
						Component.empty()
					))
					it.addEnchant(Enchantment.values().first(), 1, true)
					it.addItemFlags(ItemFlag.HIDE_ENCHANTS)
				} else {
					it.lore(listOf(
						Component.text("No booster currently active", NamedTextColor.GRAY)
					))
					it.removeEnchantments()
				}
			}

			inventory.setItem(SPAWN_RATE_SLOT.getIndex(1), spawnItem)
			inventory.setItem(BOOSTER_SLOT.getIndex(1), boosterSlotItem)
		}, 0L, 20L)
		setOnClose {
			runnable.cancel()
		}
	}
}