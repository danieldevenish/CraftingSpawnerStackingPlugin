package wtf.nucker.customspawners.data.storage

import org.bukkit.entity.Player
import wtf.nucker.customspawners.data.PlayerData
import wtf.nucker.customspawners.data.SpawnerData
import java.util.UUID

interface DataStorage {

	fun retrievePlayerData(uuid: UUID): PlayerData

	fun retrievePlayerData(player: Player): PlayerData {
		return retrievePlayerData(player.uniqueId)
	}

	fun updatePlayerData(uuid: UUID, newData: PlayerData)

	fun retrieveSpawnerData(id: String): SpawnerData

	fun updateSpawnerData(id: String, newData: SpawnerData)

	fun getAllSpawnerData(): Map<String, SpawnerData>
}