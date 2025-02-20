package wtf.nucker.customcrafting.papi.placeholder

import org.bukkit.OfflinePlayer
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customcrafting.data.storage.DataStorage

class RequiredFuelPlaceholder(private val storage: DataStorage) : Placeholder {

	override fun match(placeholder: String): Boolean = placeholder.lowercase() == "craft_required_fuel"

	override fun parse(player: OfflinePlayer?, placeholder: String): String {
		if(player == null) return ""
		return storage.retrievePlayerData(player.uniqueId).currentRequiredFuel?.toString() ?: ""
	}
}