package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.World
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Named
import revxrsal.commands.annotation.Subcommand
import revxrsal.commands.bukkit.EntitySelector
import wtf.nucker.customspawners.spawners.SpawnerManager

@Command("spawner")
class SpawnerCommand(private val spawnerManager: SpawnerManager) {

	@Subcommand("give")
	fun give(sender: CommandSender, target: Player, spawner: String) {
		val item = spawnerManager.generateUninfusedSpawnerItem(spawner)
		if(item == null) {
			sender.sendMessage(Component.text("Unable to find spawner", NamedTextColor.RED))
			return
		}
		target.inventory.addItem(item)
		sender.sendMessage(Component.text("Spawner has been added"))
	}

	@Subcommand("locate player <player> all")
	fun locateAllPlayer(sender: CommandSender, @Named("player") player: EntitySelector<Player>) {
		sender.sendMessage(Component.text("no spawners"))
	}

//	@Subcommand("locate player <player> type")
//	fun locateTypePlayer(sender: CommandSender, player: Player, spawner: String) {
//		sender.sendMessage(Component.text("no spawners"))
//	}

	@Subcommand("locate world <world> all")
	fun locateAllWorld(sender: CommandSender, world: World) {
		sender.sendMessage(Component.text("no spawners"))
	}

	@Subcommand("locate world <world> type")
	fun locateTypeWorld(sender: CommandSender, world: World, spawner: String) {
		sender.sendMessage(Component.text("no spawners"))
	}

	@Subcommand("locate near all")
	fun locateAllNear(sender: CommandSender) {
		sender.sendMessage(Component.text("no spawners"))
	}

	@Subcommand("locate near type")
	fun locateTypeNear(sender: CommandSender, spawner: String) {
		sender.sendMessage(Component.text("no spawners"))
	}

	@Subcommand("locate all")
	fun locateAll(sender: CommandSender) {
		sender.sendMessage(Component.text("no spawners"))
	}

	@Subcommand("locate type")
	fun locateType(sender: CommandSender, spawner: String) {
		sender.sendMessage(Component.text("no spawners"))
	}
}