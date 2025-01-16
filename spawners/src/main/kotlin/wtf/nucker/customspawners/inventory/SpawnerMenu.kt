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
import wtf.nucker.customspawners.booster.Booster
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.spawners.Spawner
import wtf.nucker.customspawners.spawners.SpawnerManager
import wtf.nucker.customspawners.util.ComponentsKt.placeholder
import wtf.nucker.customspawners.util.ComponentsKt.placeholderAPI
import wtf.nucker.customspawners.util.InventoryFrameworkKt.addSingleItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.backgroundPane
import wtf.nucker.customspawners.util.InventoryFrameworkKt.getIndex
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toGuiItem
import wtf.nucker.customspawners.util.InventoryFrameworkKt.toHolder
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
	config: SettingsConfig.MenusConfig.SpawnerMenuConfig,
	private val messages: MessagesConfig
) : ChestGui(6, Component.text("${spawner.id} spawner").toHolder()) {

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

		addSingleItem((if(spawner.enableHologram) config.hologramEnabledItem else config.hologramDisabledItem).toGuiItem {
			spawner.enableHologram = !spawner.enableHologram
			spawnerManager.updateSpawner(spawner)
			if(spawner.enableHologram) {
				it.whoClicked.sendMessage(messages.hologramEnabled.placeholderAPI(it.whoClicked))
				it.inventory.setItem(HOLOGRAM_TOGGLE_SLOT.getIndex(1), config.hologramEnabledItem)
			} else {
				it.whoClicked.sendMessage(messages.hologramDisabled.placeholderAPI(it.whoClicked))
				it.inventory.setItem(HOLOGRAM_TOGGLE_SLOT.getIndex(1), config.hologramDisabledItem)
			}
		}, HOLOGRAM_TOGGLE_SLOT)
		setOnGlobalClick {
			if(it.slot == HOLOGRAM_TOGGLE_SLOT.getIndex(1)) it.isCancelled = true
		}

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

		val quantityItem = config.quantityItem
		quantityItem.editMeta {
			it.itemName(it.itemName().placeholder("spawn_quantity", settings.spawnQuantity))
			val newLore = it.lore()?.map { line -> line.placeholder("spawn_quantity", settings.spawnQuantity) }?.toMutableList() ?: mutableListOf()
			newLore.addAll(settings.spawns
				.map { spawner ->
					(if(spawner.group != "") settings.groupChances[spawner.group]!! else spawner.chance) to spawner
				}
				.map { spawn ->
					Component.text("${spawn.second.id} (${spawn.second.type}) - ${spawn.first}", NamedTextColor.DARK_GREEN)
						.decoration(TextDecoration.ITALIC, false)
				})
			it.lore(newLore)
		}
		addSingleItem(quantityItem.toGuiItem(), QUANTITY_ITEM_SLOT)

		val spawnRateItem = ItemStack(Material.CLOCK)
		spawnRateItem.editMeta {
			it.itemName(Component.text("Spawn Rate", NamedTextColor.LIGHT_PURPLE))
		}
		addSingleItem(spawnRateItem.toGuiItem(), SPAWN_RATE_SLOT)

		val runnable = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, Runnable {
			val spawnItem = inventory.getItem(SPAWN_RATE_SLOT.getIndex(1))!!
			val newSpawnTime = ((spawner.lastTrigger + settings.spawnRate.seconds.inWholeMilliseconds) - System.currentTimeMillis()).milliseconds.inWholeSeconds
			spawnItem.editMeta {
				it.lore(listOf(
					Component.text("Spawn Rate: ${settings.spawnRate}").decoration(TextDecoration.ITALIC, false),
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