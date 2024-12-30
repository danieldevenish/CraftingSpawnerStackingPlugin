package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.annotation.Optional
import revxrsal.commands.annotation.Subcommand
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.customspawners.data.storage.DataStorage

@Command("fuel")
class EctoplasmCommand(private val storage: DataStorage) {

	@Subcommand("view")
	@CommandPermission("customspawners.fuel.view")
	fun viewFuel(player: Player, @Optional target: Player = player) {
		val data = storage.retrievePlayerData(target)
		player.sendMessage(Component.text(data.fuel))
	}

	@Subcommand("set")
	fun setFuel(sender: CommandSender, target: Player, amount: Int) {
		val data = storage.retrievePlayerData(target)
		data.fuel = amount
		storage.updatePlayerData(target.uniqueId, data)
		sender.sendMessage(Component.text("Updated!"))
	}
}