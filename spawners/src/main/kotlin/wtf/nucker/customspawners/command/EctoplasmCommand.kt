package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import revxrsal.commands.annotation.Command
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.customspawners.data.storage.DataStorage

class EctoplasmCommand(private val storage: DataStorage) {

	@Command("ectoplasm")
	@CommandPermission("customspawners.ectoplasm")
	fun ectoplasmCommand(player: Player) {
		val data = storage.retrievePlayerData(player)
		player.sendMessage(Component.text(data.eco))
	}
}