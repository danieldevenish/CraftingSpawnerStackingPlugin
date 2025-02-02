package wtf.nucker.customcrafting.recipe.shape

import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class FluidRecipeShape(val items: List<RecipeShape.CraftingEntry> = emptyList()) : RecipeShape {

	init {
		if(items.size > 9) throw IllegalArgumentException("Given invalid number items for fluid recipe. Must be 9 or less.")
	}

	override fun calculateCraft(input: List<ItemStack>): Boolean {
		if(input.size > 9) return false
		this.items.forEach { requirement ->
			if(input.none { requirement.equals(it) }) return false
		}
		return true
	}
}