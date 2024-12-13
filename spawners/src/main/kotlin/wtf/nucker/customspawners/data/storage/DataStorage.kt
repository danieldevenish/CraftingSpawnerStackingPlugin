package wtf.nucker.customspawners.data.storage

import org.bukkit.entity.Player
import wtf.nucker.customspawners.data.PlayerData
import java.util.UUID

interface DataStorage {

	fun retrieveData(uuid: UUID): PlayerData

	fun retrieveData(player: Player): PlayerData {
		return retrieveData(player.uniqueId)
	}

	fun updateData(uuid: UUID, newData: PlayerData)
}