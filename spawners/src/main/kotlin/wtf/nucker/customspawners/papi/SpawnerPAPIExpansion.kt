package wtf.nucker.customspawners.papi

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import wtf.nucker.customspawners.CustomSpawners
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.papi.placeholder.FuelPlaceholder
import wtf.nucker.customspawners.papi.placeholder.Placeholder

class SpawnerPAPIExpansion(private val plugin: CustomSpawners, storage: DataStorage) : PlaceholderExpansion() {

	private val placeholders: List<Placeholder> = listOf(
		FuelPlaceholder(storage)
	)

	override fun getIdentifier(): String = plugin.name.lowercase()

	override fun getAuthor(): String = plugin.pluginMeta.authors.joinToString(", ")

	override fun getVersion(): String = plugin.pluginMeta.version

	override fun persist(): Boolean = true

	override fun onRequest(player: OfflinePlayer?, params: String): String? {
		val placeholder = placeholders.firstOrNull { it.match(params) }.also { println("it=$it") } ?: return null
		return placeholder.parse(player, params)
	}
}