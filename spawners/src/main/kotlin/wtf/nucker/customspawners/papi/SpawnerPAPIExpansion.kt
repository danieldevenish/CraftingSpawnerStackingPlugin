package wtf.nucker.customspawners.papi

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.command.Placeholder

class SpawnerPAPIExpansion(private val plugin: CustomSpawners) : PlaceholderExpansion() {

	private val placeholders: Map<String, Placeholder> = mapOf(

	)

	override fun getIdentifier(): String = plugin.name.lowercase()

	override fun getAuthor(): String = plugin.pluginMeta.authors.joinToString(", ")

	override fun getVersion(): String = plugin.pluginMeta.version

	override fun persist(): Boolean = true

	override fun onRequest(player: OfflinePlayer?, params: String): String? {
		val placeholder = placeholders[params.lowercase()] ?: return null
		return placeholder.parse(player)
	}
}