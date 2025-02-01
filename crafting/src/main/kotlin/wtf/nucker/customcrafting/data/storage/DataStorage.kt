package wtf.nucker.customcrafting.data.storage

import org.bukkit.entity.Player
import wtf.nucker.customcrafting.data.PlayerData
import java.util.*

interface DataStorage {

	fun retrievePlayerData(uuid: UUID): PlayerData

	fun retrievePlayerData(player: Player): PlayerData {
		return retrievePlayerData(player.uniqueId)
	}

	fun updatePlayerData(uuid: UUID, newData: PlayerData)
}