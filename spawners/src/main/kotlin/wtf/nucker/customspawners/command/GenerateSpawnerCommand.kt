package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.DefaultFor
import revxrsal.commands.annotation.Subcommand
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.inventory.InfusionMenu
import wtf.nucker.customspawners.spawners.SpawnerManager

@Command("genspawner")
class GenerateSpawnerCommand(private val spawnerManager: SpawnerManager, private val storage: DataStorage) {

	@DefaultFor("genspawner")
	fun spawnerMenuCommand(player: Player) {
		val menu = InfusionMenu(spawnerManager, storage)
		menu.show(player)
	}

	@Subcommand("infused")
	fun generateSpawnerCommand(player: Player, name: String) {
		val item = spawnerManager.generateSpawnerItem(name)
		if(item == null) {
			player.sendMessage(Component.text("Unable to find item", NamedTextColor.RED))
			return
		}
		player.inventory.addItem(item)
		player.sendMessage(Component.text("Item has been added"))
	}

	@Subcommand("uninfused")
	fun uninfusedSpawner(player: Player, name: String) {
		val item = spawnerManager.generateUninfusedSpawnerItem(name)
		if(item == null) {
			player.sendMessage(Component.text("Unable to find spawner", NamedTextColor.RED))
			return
		}
		player.inventory.addItem(item)
		player.sendMessage(Component.text("Spawner has been added"))
	}
}