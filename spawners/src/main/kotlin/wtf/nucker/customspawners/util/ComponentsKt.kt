package wtf.nucker.customspawners.util

import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.Bukkit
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
			val minimessage = MiniMessage.miniMessage().serialize(this)
			return MiniMessage.miniMessage().deserialize(minimessage, TagResolver.resolver("papi") { argumentQueue: ArgumentQueue, _ ->
				val papiPlaceholder = argumentQueue.popOr("papi tag requires an argument").value()
				val parsedPlaceholder = PlaceholderAPI.setPlaceholders(player, "%$papiPlaceholder%")

				val componentPlaceholder: Component =
					LegacyComponentSerializer.legacySection().deserialize(parsedPlaceholder)
				Tag.selfClosingInserting(componentPlaceholder)
			})
		} else return this
	}
}