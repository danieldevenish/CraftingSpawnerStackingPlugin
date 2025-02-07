package wtf.nucker.customcrafting.command

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.playerExecutor
import wtf.nucker.customcrafting.inventory.CraftingMenu
import wtf.nucker.customcrafting.recipe.RecipeManager

class CraftCommand(recipeManager: RecipeManager) {

	init {
		commandTree("craft") {
			playerExecutor { sender, _ ->
				val menu = CraftingMenu(recipeManager)
				menu.show(sender)
			}
		}
	}
}