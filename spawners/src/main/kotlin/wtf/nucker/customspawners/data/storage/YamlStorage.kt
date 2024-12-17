package wtf.nucker.customspawners.data.storage

import org.bukkit.Location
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

	override fun addSpawnerData(data: SpawnerData) {
		val newList = listOf(getSpawnerData(), data)
		file.node("spawners").set(newList)
	}

	override fun removeSpawnerData(location: Location) {
		TODO("Not yet implemented")
	}

	override fun getSpawnerData(): List<SpawnerData> {
		return file.node("spawners").getList(SpawnerData::class.java)!!
	}
}