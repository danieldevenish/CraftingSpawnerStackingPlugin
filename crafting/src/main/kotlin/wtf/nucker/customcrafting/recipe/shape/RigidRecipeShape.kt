package wtf.nucker.customcrafting.recipe.shape

import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class RigidRecipeShape(val items: List<RecipeShape.CraftingEntry> = emptyList()) : RecipeShape {

	init {
		if(items.size != 9) throw IllegalArgumentException("Given invalid number items for rigid recipe. Must be exactly 9.")
	}

	override fun calculateCraft(input: List<ItemStack>): Boolean {
		if(input.size != 9) return false
		repeat(9 - 1) {
			if(!this.items[it].equals(input[it])) return false
		}
		return true
  	}

}