package wtf.nucker.customspawners.command

import org.bukkit.OfflinePlayer

interface Placeholder {

	val identifier: String

	fun parse(player: OfflinePlayer?): String
}