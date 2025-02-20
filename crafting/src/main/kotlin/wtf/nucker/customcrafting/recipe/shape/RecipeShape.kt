package wtf.nucker.customcrafting.recipe.shape

import org.bukkit.inventory.ItemStack
import wtf.nucker.customcrafting.recipe.MatchItem

interface RecipeShape {

	fun calculateCraft(input: List<ItemStack>): Boolean

	val items: List<MatchItem>
}