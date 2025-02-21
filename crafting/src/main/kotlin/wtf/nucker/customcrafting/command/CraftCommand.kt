package wtf.nucker.customcrafting.command

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.playerExecutor
import wtf.nucker.customcrafting.config.MessagesConfig
import wtf.nucker.customcrafting.config.SettingsConfig
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.inventory.CraftingMenu
import wtf.nucker.customcrafting.recipe.RecipeManager

class CraftCommand(recipeManager: RecipeManager, dataStorage: DataStorage, config: SettingsConfig, messages: MessagesConfig) {

	init {
		commandTree("construct") {
			playerExecutor { sender, _ ->
				val menu = CraftingMenu(recipeManager, dataStorage, config.menus, messages)
				menu.show(sender)
			}
		}
	}
}