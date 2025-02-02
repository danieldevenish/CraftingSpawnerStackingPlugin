package wtf.nucker.customspawners.data.storage

import org.bukkit.Location
import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.customspawners.CustomSpawners.Companion.CONFIG_FOLDER
import wtf.nucker.customspawners.data.PlayerData
import wtf.nucker.customspawners.data.SpawnerData
import java.util.*


class YamlStorage : DataStorage {

	private val loader: YamlConfigurationLoader = ConfigManager.retrieveLoaderYaml("data.yml", CONFIG_FOLDER)
	private var file: CommentedConfigurationNode = loader.load()

	fun reload() {
		file = loader.load()
	}

	override fun retrievePlayerData(uuid: UUID): PlayerData {
		val section = file.node("player").node(uuid.toString())
		if(section.empty()) {
			val data = PlayerData()
			section.set(data)
			loader.save(file)
			return data
		}
		return section.get(PlayerData::class.java)!!
	}

	override fun updatePlayerData(uuid: UUID, newData: PlayerData) {
		val section = file.node("player").node(uuid.toString())
		section.set(newData)
		loader.save(file)
	}

	override fun addSpawnerData(data: SpawnerData) {
		val newList = getSpawnerData().toMutableList().also { it.add(data) }
		file.node("spawners").setList(SpawnerData::class.java, newList)
		loader.save(file)
	}

	override fun removeSpawnerData(location: Location) {
		val newList = getSpawnerData()
			.toMutableList()
		newList.removeAll { it.location == location }

		file.node("spawners").setList(SpawnerData::class.java, newList)
		loader.save(file)
	}

	override fun getSpawnerData(): List<SpawnerData> {
		return file.node("spawners").getList(SpawnerData::class.java)!!
	}
}