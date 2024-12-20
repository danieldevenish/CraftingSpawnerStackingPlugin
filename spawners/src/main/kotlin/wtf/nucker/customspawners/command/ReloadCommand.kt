package wtf.nucker.customspawners.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import revxrsal.commands.annotation.Command
import revxrsal.commands.bukkit.annotation.CommandPermission
import wtf.nucker.customspawners.CustomSpawners

class ReloadCommand(private val plugin: CustomSpawners) {

	@Command("reloadspawners")
	@CommandPermission("customspawners.reload")
	fun reloadCommand(sender: CommandSender) {
		plugin.reloadConfigs()
		sender.sendMessage(Component.text("Configs reloaded", NamedTextColor.GREEN))
	}
}