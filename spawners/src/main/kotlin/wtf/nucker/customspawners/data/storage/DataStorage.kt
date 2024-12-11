package wtf.nucker.customspawners.data.storage

import wtf.nucker.customspawners.data.PlayerData
import java.util.UUID

interface DataStorage {

	fun retrieveData(uuid: UUID): PlayerData

	fun updateData(uuid: UUID, newData: PlayerData)
}