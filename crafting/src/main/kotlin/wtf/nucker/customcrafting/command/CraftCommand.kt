package wtf.nucker.customcrafting.command

import dev.jorel.commandapi.kotlindsl.*
import org.bukkit.entity.Player
import wtf.nucker.core.ComponentsKt.placeholder
import wtf.nucker.core.ComponentsKt.placeholderAPI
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
			literalArgument("fuel") {
				literalArgument("view") {
					withPermission("customcrafting.fuel.view")
					playerArgument("target", true) {
						playerExecutor { sender, args ->
							val target: Player = args["player"] as? Player ?: sender
							val data = dataStorage.retrievePlayerData(target)

							sender.sendMessage(
								messages.viewFuel.placeholder("fuel", data.fuel).placeholder("player", target.name).placeholderAPI(sender)
							)
						}
					}
				}

				literalArgument("set") {
					withPermission("customcrafting.fuel.set")
					playerArgument("target") {
						integerArgument("amount") {
							anyExecutor { sender, args ->
								val target: Player by args
								val data = dataStorage.retrievePlayerData(target)

								data.fuel = args["amount"] as Int
								dataStorage.updatePlayerData(target.uniqueId, data)
								sender.sendMessage(
									messages.updatedFuel
										.placeholder("fuel", args["amount"] as Int)
										.placeholder("player", target.name)
										.placeholderAPI(sender)
								)
							}
						}
					}
				}
			}
		}
	}
}