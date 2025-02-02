package wtf.nucker.customcrafting.recipe

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import wtf.nucker.customcrafting.recipe.shape.FluidRecipeShape
import wtf.nucker.customcrafting.recipe.shape.RecipeShape

@ConfigSerializable
data class CustomRecipe(
	val requiredFuel: Int = 50,
	val requiredTime: Int = 20,
	val shape: RecipeShape = FluidRecipeShape(MutableList(8) { RecipeShape.CraftingEntry.blank() }.apply { add(
		RecipeShape.CraftingEntry()) }),
	val result: ItemStack = ItemStack(Material.STONE),
) {
}
