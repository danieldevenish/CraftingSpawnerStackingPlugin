package wtf.nucker.customspawners.papi

import org.bukkit.OfflinePlayer

interface Placeholder {

	fun match(player: OfflinePlayer?, placeholder: String): Boolean

	fun parse(player: OfflinePlayer?): String
}