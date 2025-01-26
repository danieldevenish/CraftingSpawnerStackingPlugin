package wtf.nucker.core.placeholder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.Plugin

abstract class GenericPAPIExpansion : PlaceholderExpansion() {
	abstract val subPlaceholders: List<Placeholder>

	abstract val basePlugin: Plugin

	override fun getIdentifier(): String = basePlugin.name.lowercase()

	override fun getAuthor(): String = basePlugin.pluginMeta.authors.joinToString(", ")

	override fun getVersion(): String = basePlugin.pluginMeta.version

	override fun persist(): Boolean = true

	override fun onRequest(player: OfflinePlayer?, params: String): String? {
		val placeholder = subPlaceholders.firstOrNull { it.match(params) }.also { println("it=$it") } ?: return null
		return placeholder.parse(player, params)
	}
}