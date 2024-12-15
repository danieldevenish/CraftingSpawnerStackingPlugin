package wtf.nucker.customspawners.data.storage

import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SpawnerConfig
import wtf.nucker.customspawners.data.PlayerData
import wtf.nucker.customspawners.data.SpawnerData
import java.util.*


class YamlStorage : DataStorage {

	private val loader: YamlConfigurationLoader = ConfigManager.retrieveLoaderYaml("data.yml")
	private val file: CommentedConfigurationNode = loader.load()


	override fun retrievePlayerData(uuid: UUID): PlayerData {
		val section = file.node("player.$uuid")
		if(section.empty()) {
			val data = PlayerData()
			section.set(data)
			loader.save(file)
			return data
		}
		return section.get(PlayerData::class.java)!!
	}

	override fun updatePlayerData(uuid: UUID, newData: PlayerData) {
		val section = file.node("player.$uuid")
		section.set(newData)
		loader.save(file)
	}

	override fun retrieveSpawnerData(id: String): SpawnerData {
		val section = file.node("spawner.$id")
		if(section.empty()) {
			val data = SpawnerData()
			section.set(data)
			loader.save(file)
			return data
		}
		return section.get(SpawnerData::class.java)!!
	}

	override fun updateSpawnerData(id: String, newData: SpawnerData) {
		val section = file.node("spawner.$id")
		section.set(newData)
		loader.save(file)
	}

	override fun getAllSpawnerData(): Map<String, SpawnerData> {
		return file.node("spawner").childrenList().associate { it.key().toString() to it.get(SpawnerData::class.java)!! }
	}
}