package wtf.nucker.customcrafting.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class SettingsConfig(
	val menus: MenusConfig = MenusConfig(),
) {

	@ConfigSerializable
	data class MenusConfig(
		val craftingMenu: CraftingMenuConfig = CraftingMenuConfig(),
		val recipeMenu: RecipeMenuConfig = RecipeMenuConfig(),
	) {
		@ConfigSerializable
		data class CraftingMenuConfig(
			val craftingTitle: Component = Component.text("Crafting"),
			val previewTitle: Component = Component.text("Preview %recipe%"),
			val backgroundItem: ItemStack = ItemStack(Material.BLACK_STAINED_GLASS_PANE),
			val cancelItem: ItemStack = ItemStack(Material.RED_STAINED_GLASS_PANE).apply {
				editMeta {
					it.itemName(Component.text("Cancel", NamedTextColor.RED))
					it.lore(listOf(
						Component.text("Cancel crafting process", NamedTextColor.GRAY)
					))
				}
			},
			val startItem: ItemStack = ItemStack(Material.GREEN_STAINED_GLASS_PANE).apply {
				editMeta {
					it.itemName(Component.text("Start", NamedTextColor.RED))
					Component.text("Start crafting process", NamedTextColor.GRAY)
				}
			},
			val recipeItem: ItemStack = ItemStack(Material.BOOK),
			val toolItem: ItemStack = ItemStack(Material.SMITHING_TABLE)
		)
		@ConfigSerializable
		data class RecipeMenuConfig(
			val title: Component = Component.text("Custom Recipes"),
			val backgroundItem: ItemStack = ItemStack(Material.BLACK_STAINED_GLASS_PANE),
			val nextPageItem: ItemStack = ItemStack(Material.ARROW).apply {
				editMeta { it.itemName(Component.text("Next Page", NamedTextColor.GREEN)) }
			},
			val previousPageItem: ItemStack = ItemStack(Material.ARROW).apply {
				editMeta { it.itemName(Component.text("Previous Page", NamedTextColor.RED)) }
			}
		)
	}
}