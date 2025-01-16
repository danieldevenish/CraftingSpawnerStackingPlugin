package wtf.nucker.customspawners.command

import dev.jorel.commandapi.kotlindsl.*
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.World
import org.bukkit.entity.Player
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.booster.BoosterManager
import wtf.nucker.customspawners.config.MessagesConfig
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.inventory.InfusionMenu
import wtf.nucker.customspawners.spawners.Spawner
import wtf.nucker.customspawners.spawners.SpawnerManager
import wtf.nucker.customspawners.util.ComponentsKt.placeholder
import wtf.nucker.customspawners.util.ComponentsKt.placeholderAPI
import wtf.nucker.customspawners.util.CuboidArea

class SpawnerCommand(
	plugin: CustomSpawners,
	private val spawnerManager: SpawnerManager,
	storage: DataStorage,
	infusionMenuConfig: SettingsConfig.MenusConfig.InfusionMenuConfig,
	messages: MessagesConfig,
	boosterManager: BoosterManager) {

	init {
		commandTree("spawners") {
			playerExecutor { sender, _ ->
				val menu = InfusionMenu(spawnerManager, storage, infusionMenuConfig, messages)
				menu.show(sender)
			}

			literalArgument("reload") {
				anyExecutor { sender, _ ->
					plugin.reloadConfigs()
					sender.sendMessage(messages.pluginReloaded.placeholderAPI(sender))
				}
			}

			literalArgument("give") {
				playerArgument("target") {
					stringArgument("type") {
						anyExecutor { sender, args ->
							val item = spawnerManager.generateUninfusedSpawnerItem(args["type"] as String)
							if (item == null) {
								sender.sendMessage(
									messages.unableToFindSpawner.placeholder(
										"spawner",
										args["type"] as String
									).placeholderAPI(sender)
								)
								return@anyExecutor
							}
							(args["target"] as Player).inventory.addItem(item)
							sender.sendMessage(messages.spawnerAdded.placeholder("spawner", args["type"] as String).placeholderAPI(sender))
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
							if (boosterConfig == null) {
								sender.sendMessage(
									messages.unableToFindBooster.placeholder(
										"booster",
										args["booster"] as String
									).placeholderAPI(sender)
								)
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
								val target: Player by args
								sender.sendMessage(locateSpawnersToComponent { it.placedBy.uniqueId == target.uniqueId }.placeholderAPI(sender))
							}
						}
						literalArgument("type") {
							stringArgument("type") {
								anyExecutor { sender, args ->
									val type: String by args
									val target: Player by args
									sender.sendMessage(locateSpawnersToComponent {
										it.placedBy.uniqueId == target.uniqueId && it.id == type
									}.placeholderAPI(sender))
								}
							}
						}
					}
				}

				literalArgument("world") {
					worldArgument("world") {
						literalArgument("all") {
							anyExecutor { sender, args ->
								val world: World by args
								sender.sendMessage(locateSpawnersToComponent { it.block.world.name == world.name }.placeholderAPI(sender))
							}
						}
						literalArgument("type") {
							stringArgument("type") {
								anyExecutor { sender, args ->
									val world: World by args
									val type: String by args
									sender.sendMessage(locateSpawnersToComponent {
										it.block.world.name == world.name && it.id == type
									}.placeholderAPI(sender))
								}
							}
						}
					}
				}

				literalArgument("near") {
					literalArgument("all") {
						playerExecutor { sender, args ->
							val area = CuboidArea.createCuboidFromCenter(sender.location, 15, 15, 15)
							sender.sendMessage(locateSpawnersToComponent { it.block.location in area }.placeholderAPI(sender))
						}
					}
					literalArgument("type") {
						stringArgument("type") {
							playerExecutor { sender, args ->
								val area = CuboidArea.createCuboidFromCenter(sender.location, 15, 15, 15)
								val type: String by args
								sender.sendMessage(locateSpawnersToComponent { it.block.location in area && it.id == type }.placeholderAPI(sender))
							}
						}
					}
				}

				literalArgument("all") {
					anyExecutor { sender, _ ->
						sender.sendMessage(locateSpawnersToComponent().placeholderAPI(sender))
					}
				}
				literalArgument("type") {
					stringArgument("type") {
						anyExecutor { sender, args ->
							val type: String by args
							sender.sendMessage(locateSpawnersToComponent { it.id == type }.placeholderAPI(sender))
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
								messages.viewFuel.placeholder("fuel", data.fuel).placeholder("player", target.name).placeholderAPI(sender)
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
			literalArgument("generate") {
				literalArgument("uninfused") {
					stringArgument("type") {
						playerExecutor { sender, args ->
							val item = spawnerManager.generateUninfusedSpawnerItem(args["type"] as String)
							if (item == null) {
								sender.sendMessage(
									messages.unableToFindSpawner.placeholder(
										"spawner",
										args["type"] as String
									).placeholderAPI(sender)
								)
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(messages.spawnerGiven.placeholder("spawner", args["type"] as String).placeholderAPI(sender))
						}
					}
				}
				literalArgument("infused") {
					stringArgument("type") {
						playerExecutor { sender, args ->
							val item = spawnerManager.generateSpawnerItem(args["type"] as String)
							if (item == null) {
								sender.sendMessage(
									messages.unableToFindSpawner.placeholder(
										"spawner",
										args["type"] as String
									).placeholderAPI(sender)
								)
								return@playerExecutor
							}
							sender.inventory.addItem(item)
							sender.sendMessage(messages.spawnerGiven.placeholder("spawner", args["type"] as String).placeholderAPI(sender))
						}
					}
				}
			}
		}
	}

	private fun locateSpawnersToComponent(filter: (Spawner) -> Boolean = { true }): Component {
		val spawners = spawnerManager.spawnerData()
		var message = Component.text("All Spawners located: ", NamedTextColor.DARK_GREEN)
		spawners
			.filter(filter)
			.onEach {
				val location = it.block.location
				val teleportComp = Component.text("Teleport", NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
					.clickEvent(ClickEvent.suggestCommand("/teleport ${location.x} ${location.y} ${location.z}"))
				message = message.append(
					Component.newline()
						.append(Component.text("${it.id} placed by ${it.placedBy.name}- "))
						.append(teleportComp)
				)
			}
			.also { if(it.isEmpty()) return@locateSpawnersToComponent Component.text("No spawners found", NamedTextColor.RED) }
		return message
	}
}