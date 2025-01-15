package wtf.nucker.customspawners.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

@ConfigSerializable
data class SettingsConfig(
	val storage: StorageSettings = StorageSettings(),
	val taskFrequency: Long = 1L,
	val nearbyRange: Int = 15,
	val menus: MenusConfig = MenusConfig(),
) {
	@ConfigSerializable
	data class StorageSettings(
		val type: String = "yaml",
		@Comment("Leave blank for non database types")
		val connectionUri: String = "",
		val username: String = "",
		val password: String = "",
	)

	@ConfigSerializable
	data class MenusConfig(
		val infusionMenu: InfusionMenuConfig = InfusionMenuConfig(),
		val spawnerMenu: SpawnerMenuConfig = SpawnerMenuConfig()
	) {
		@ConfigSerializable
		data class InfusionMenuConfig(
			val title: Component = Component.text("Infusing"),
			val backgroundItem: ItemStack = ItemStack(Material.BLACK_STAINED_GLASS_PANE),
			val cancelItem: ItemStack = ItemStack(Material.RED_STAINED_GLASS_PANE).apply {
				editMeta {
					it.itemName(Component.text("Cancel", NamedTextColor.RED))
					it.lore(listOf(
						Component.text("Cancel infusion process", NamedTextColor.GRAY)
					))
				}
			},
			val timeItem: ItemStack = ItemStack(Material.CLOCK),
			val startItem: ItemStack = ItemStack(Material.GREEN_STAINED_GLASS_PANE).apply {
				editMeta {
					it.itemName(Component.text("Start", NamedTextColor.RED))
					Component.text("Start infusion process", NamedTextColor.GRAY)
				}
			},
		)
		@ConfigSerializable
		data class SpawnerMenuConfig(
			val title: Component = Component.text("%spawner% spawner"),
			val hologramEnabledItem: ItemStack = ItemStack(Material.ENDER_EYE).apply {
				editMeta {
					it.itemName(Component.text("Toggle Hologram", NamedTextColor.DARK_AQUA))
					it.lore(listOf(
						Component.text("Click here to toggle the hologram of the spawner", NamedTextColor.GRAY)
					))
				}
			},
			val hologramDisabledItem: ItemStack = ItemStack(Material.ENDER_EYE).apply {
				editMeta {
					it.itemName(Component.text("Toggle Hologram", NamedTextColor.DARK_AQUA))
					it.lore(listOf(
						Component.text("Click here to toggle the hologram of the spawner", NamedTextColor.GRAY)
					))
				}
			},
			// TODO: Implement dynamic items (updating)
//			val inactiveBoosterItem: ItemStack = ItemStack(Material.EMERALD).apply {
//				editMeta {
//					it.itemName(Component.text("Current Booster: None active", NamedTextColor.LIGHT_PURPLE))
//					it.lore(listOf(
//						Component.text("No booster currently active", NamedTextColor.GRAY)
//					))
//					it.removeEnchantments()
//				}
//			},
//			val activeBoosterItem: ItemStack = ItemStack(Material.EMERALD).apply {
//				editMeta {
//					it.itemName(Component.text("Current Booster: None active", NamedTextColor.LIGHT_PURPLE))
//					it.lore(listOf(
//						Component.empty(),
//						Component.text("Current Booster: %booster%").decoration(TextDecoration.ITALIC, false),
//						Component.text("Expires in: %remaining_seconds%s")
//							.decoration(TextDecoration.ITALIC, false),
//						Component.text("Rate Modifier: %rate_modifier%%").decoration(TextDecoration.ITALIC, false),
//						Component.text("Quantity Modifier: %quantity_modifier%%").decoration(
//							TextDecoration.ITALIC, false),
//						Component.empty()
//					))
//					it.addEnchant(Enchantment.values().first(), 1, true)
//					it.addItemFlags(ItemFlag.HIDE_ENCHANTS)
//				}
//			},
			val quantityItem: ItemStack = ItemStack(Material.PAPER).apply {
				editMeta {
					it.itemName(Component.text("Quantity: %spawn_quantity%", NamedTextColor.LIGHT_PURPLE))
				}
			},
		)
	}
}