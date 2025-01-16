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
	}
}