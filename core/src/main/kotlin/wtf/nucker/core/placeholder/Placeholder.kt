package wtf.nucker.core.placeholder

import org.bukkit.OfflinePlayer

interface Placeholder {

	fun match(placeholder: String): Boolean

	fun parse(player: OfflinePlayer?, placeholder: String): String
}