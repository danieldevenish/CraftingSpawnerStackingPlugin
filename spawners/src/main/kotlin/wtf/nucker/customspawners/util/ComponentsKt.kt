package wtf.nucker.customspawners.util

import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player


object ComponentsKt {
	fun Component.replaceLiteral(literalMatch: String, replacement: String): Component {
		return replaceText { it.matchLiteral(literalMatch).replacement(replacement) }
	}

	fun Component.replaceLiteral(literalMatch: String, replacement: Any) = replaceLiteral(literalMatch, replacement.toString())

	fun Component.placeholder(placeholder: String, value: String) = replaceLiteral("%$placeholder%", value)

	fun Component.placeholder(placeholder: String, value: Any) = replaceLiteral("%$placeholder%", value)

	fun Component.placeholderAPI(player: Player): Component {
		if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
			val miniMessage = MiniMessage.miniMessage()
			val text = PlaceholderAPI.setPlaceholders(player, miniMessage.serialize(this))
			return miniMessage.deserialize(text)
		} else return this
	}

	fun Component.placeholderAPI(sender: CommandSender) = if(sender is Player) placeholderAPI(sender) else this
}