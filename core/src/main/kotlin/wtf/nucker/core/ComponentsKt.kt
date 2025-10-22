package wtf.nucker.core

import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack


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

    fun ItemStack.itemPlaceholder(placeholder: String, value: Any): ItemStack {
        editMeta { meta ->
            // use meta.displayName() (qualified) so we operate on the actual meta instance
            meta.displayName()?.let { current ->
                meta.displayName(current.placeholder(placeholder, value))
            }

            // map lore safely using the meta's current lore
            meta.lore()?.let { lore ->
                meta.lore(lore.map { it.placeholder(placeholder, value) })
            }
        }
        return this
    }
}