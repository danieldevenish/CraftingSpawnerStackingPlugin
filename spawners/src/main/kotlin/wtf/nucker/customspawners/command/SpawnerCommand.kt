package wtf.nucker.customspawners.command

import dev.jorel.commandapi.kotlindsl.*
import net.kyori.adventure.text.TextReplacementConfig
import org.bukkit.entity.Player
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.inventory.InfusionMenu
import wtf.nucker.customspawners.spawners.SpawnerManager

class SpawnerCommand(plugin: CustomSpawners, spawnerManager: SpawnerManager, storage: DataStorage, messages: MessagesConfig, boosterManager: BoosterManager) {

	init {
		commandTree("spawners") {
			playerExecutor { sender, _ ->
				val menu = InfusionMenu(spawnerManager, storage, messages)
				menu.show(sender)
			}

			literalArgument("reload") {
				anyExecutor { sender, _ ->
					plugin.reloadConfigs()
					sender.sendMessage(messages.pluginReloaded)
				}
			}

			literalArgument("give") {
				playerArgument("target") {
					stringArgument("type") {
						anyExecutor { sender, args ->
							val item = spawnerManager.generateUninfusedSpawnerItem(args["type"] as String)
							if(item == null) {
								sender.sendMessage(messages.unableToFindSpawner)
								return@anyExecutor
							}
							(args["target"] as Player).inventory.addItem(item)
							sender.sendMessage(messages.spawnerAdded)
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
								sender.sendMessage(messages.unableToFindBooster)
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

							sender.sendMessage(
								messages.viewFuel.replaceText(TextReplacementConfig
								.builder()
								.matchLiteral("%fuel%")
								.replacement(data.fuel.toString())
								.build())
							)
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
								sender.sendMessage(messages.updatedFuel)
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
								sender.sendMessage(messages.unableToFindSpawner)
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(messages.spawnerGiven)
						}
					}
				}
				literalArgument("infused") {
					stringArgument("type") {
						playerExecutor { sender, args ->
							val item = spawnerManager.generateSpawnerItem(args["type"] as String)
							if(item == null) {
								sender.sendMessage(messages.unableToFindSpawner)
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(messages.spawnerGiven)
						}
					}
				}
			}
		}
	}
}