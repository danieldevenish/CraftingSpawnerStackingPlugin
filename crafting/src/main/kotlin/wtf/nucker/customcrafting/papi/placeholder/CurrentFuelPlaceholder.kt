package wtf.nucker.customcrafting.papi.placeholder

import org.bukkit.OfflinePlayer
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customcrafting.data.storage.DataStorage

class CurrentFuelPlaceholder(private val storage: DataStorage) : Placeholder {

	override fun match(placeholder: String): Boolean {
		return placeholder.lowercase() == "fuel"
	}

	override fun parse(player: OfflinePlayer?, placeholder: String): String {
		if(player == null) return "0"
		return storage.retrievePlayerData(player.uniqueId).fuel.toString()
	}
}