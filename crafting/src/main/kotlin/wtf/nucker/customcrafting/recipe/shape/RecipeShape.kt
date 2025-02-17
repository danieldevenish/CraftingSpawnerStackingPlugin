package wtf.nucker.customcrafting.recipe.shape

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable

interface RecipeShape {

	fun calculateCraft(input: List<ItemStack>): Boolean

	val items: List<CraftingEntry>

	@ConfigSerializable
	data class CraftingEntry(
		val item: ItemStack = ItemStack(Material.GRASS_BLOCK),
		val strictComparison: Boolean = false,
		val customItem: Boolean = false
	) {

		companion object {
			fun blank(): CraftingEntry = CraftingEntry(ItemStack(Material.AIR))
		}

		override fun equals(other: Any?): Boolean {
			if(other is ItemStack) {
				return if(strictComparison) {
					other == item
				} else if(customItem) {
					other.type == item.type && other.itemMeta?.customModelData == item.itemMeta?.customModelData
				} else {
					other.type == item.type
				}
			}
			return super.equals(other)
		}

		override fun hashCode(): Int {
			return super.hashCode()
		}
	}
}