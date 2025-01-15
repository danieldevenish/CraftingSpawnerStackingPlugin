package wtf.nucker.customspawners.papi

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import wtf.nucker.customspawners.CustomSpawners

class SpawnerPAPIExpansion(private val plugin: CustomSpawners) : PlaceholderExpansion() {

	private val placeholders: List<Placeholder> = listOf(

	)

	override fun getIdentifier(): String = plugin.name.lowercase()

	override fun getAuthor(): String = plugin.pluginMeta.authors.joinToString(", ")

	override fun getVersion(): String = plugin.pluginMeta.version

	override fun persist(): Boolean = true

	override fun onRequest(player: OfflinePlayer?, params: String): String? {
		val placeholder = placeholders.firstOrNull { it.match(player, params) } ?: return null
		return placeholder.parse(player)
	}
}