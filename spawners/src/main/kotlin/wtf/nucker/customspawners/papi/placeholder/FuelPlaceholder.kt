package wtf.nucker.customspawners.papi.placeholder

import org.bukkit.OfflinePlayer
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customspawners.data.storage.DataStorage

class FuelPlaceholder(private val storage: DataStorage) : Placeholder {

	override fun match(placeholder: String): Boolean {
		return placeholder.lowercase() == "fuel"
	}

	override fun parse(player: OfflinePlayer?, placeholder: String): String {
		if(player == null) return "0"
		return storage.retrievePlayerData(player.uniqueId).fuel.toString()
	}
}