package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.bukkit.annotation.CommandPermission

class EctoplasmCommand() {

	@Command("ectoplasm")
	@CommandPermission("customspawners.ectoplasm")
	fun ectoplasmCommand(player: Player) {
		player.sendMessage(Component.text("0"))
	}
}