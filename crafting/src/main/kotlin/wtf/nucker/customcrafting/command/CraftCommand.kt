package wtf.nucker.customcrafting.command

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.playerExecutor
import wtf.nucker.customcrafting.inventory.CraftingMenu

class CraftCommand {

	init {
		commandTree("craft") {
			playerExecutor { sender, _ ->
				val menu = CraftingMenu()
				menu.show(sender)
			}
		}
	}
}