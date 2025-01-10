package wtf.nucker.customspawners.command

import dev.jorel.commandapi.kotlindsl.*
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.inventory.InfusionMenu
import wtf.nucker.customspawners.spawners.SpawnerManager

class SpawnerCommand(plugin: CustomSpawners, spawnerManager: SpawnerManager, storage: DataStorage, boosterManager: BoosterManager) {

	init {
		commandTree("spawners") {
			playerExecutor { sender, _ ->
				val menu = InfusionMenu(spawnerManager, storage)
				menu.show(sender)
			}

			literalArgument("reload") {
				anyExecutor { sender, _ ->
					plugin.reloadConfigs()
					sender.sendMessage(Component.text("Plugin reloaded", NamedTextColor.GREEN))
				}
			}

			literalArgument("give") {
				playerArgument("target") {
					stringArgument("type") {
						anyExecutor { sender, args ->
							val item = spawnerManager.generateUninfusedSpawnerItem(args["type"] as String)
							if(item == null) {
								sender.sendMessage(Component.text("Unable to find spawner", NamedTextColor.RED))
								return@anyExecutor
							}
							(args["target"] as Player).inventory.addItem(item)
							sender.sendMessage(Component.text("Spawner has been added"))
						}
					}
				}
			}

			literalArgument("booster") {
				stringArgument("booster") {
					playerArgument("target", optional = true) {
						playerExecutor { sender, args ->
							val booster: String by args
							val target = args["target"] as? Player ?: sender

							val boosterConfig = boosterManager.getBooster(booster)
							if(boosterConfig == null) {
								sender.sendMessage(Component.text("Unable to find booster", NamedTextColor.RED))
								return@playerExecutor
							}
							target.inventory.addItem(boosterConfig.generateItem())
						}
					}
				}
			}

			literalArgument("locate") {
				literalArgument("player") {
					playerArgument("target") {
						literalArgument("all") {
							anyExecutor { sender, args ->
								sender.sendMessage("no spawners")
							}
						}
						literalArgument("type") {
							stringArgument("type") {
								anyExecutor { sender, args ->
									sender.sendMessage("no spawners")
								}
							}
						}
					}
				}

				literalArgument("world") {
					worldArgument("world") {
						literalArgument("all") {
							anyExecutor { sender, args ->
								sender.sendMessage("no spawners")
							}
						}
						literalArgument("type") {
							stringArgument("type") {
								anyExecutor { sender, args ->
									sender.sendMessage("no spawners")
								}
							}
						}
					}
				}

				literalArgument("near") {
					literalArgument("all") {
						anyExecutor { sender, args ->
							sender.sendMessage("no spawners")
						}
					}
					literalArgument("type") {
						stringArgument("type") {
							anyExecutor { sender, args ->
								sender.sendMessage("no spawners")
							}
						}
					}
				}

				literalArgument("all") {
					anyExecutor { sender, args ->
						sender.sendMessage("no spawners")
					}
				}
				literalArgument("type") {
					stringArgument("type") {
						anyExecutor { sender, args ->
							sender.sendMessage("no spawners")
						}
					}
				}
			}

			literalArgument("fuel") {
				literalArgument("view") {
					playerArgument("target", true) {
						playerExecutor { sender, args ->
							val target: Player = args["player"] as? Player ?: sender
							val data = storage.retrievePlayerData(target)

							sender.sendMessage(Component.text(data.fuel))
						}
					}
				}

				literalArgument("set") {
					playerArgument("target") {
						integerArgument("amount") {
							anyExecutor { sender, args ->
								val target: Player by args
								val data = storage.retrievePlayerData(target)

								data.fuel = args["amount"] as Int
								storage.updatePlayerData(target.uniqueId, data)
								sender.sendMessage(Component.text("Updated!"))
							}
						}
					}
				}
			}
			literalArgument("generate") {
				literalArgument("uninfused") {
					stringArgument("type") {
						playerExecutor { sender, args ->
							val item = spawnerManager.generateUninfusedSpawnerItem(args["type"] as String)
							if(item == null) {
								sender.sendMessage(Component.text("Unable to find item", NamedTextColor.RED))
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(Component.text("Item has been added"))
						}
					}
				}
				literalArgument("infused") {
					stringArgument("type") {
						playerExecutor { sender, args ->
							val item = spawnerManager.generateSpawnerItem(args["type"] as String)
							if(item == null) {
								sender.sendMessage(Component.text("Unable to find item", NamedTextColor.RED))
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(Component.text("Item has been added"))
						}
					}
				}
			}
		}
	}
}