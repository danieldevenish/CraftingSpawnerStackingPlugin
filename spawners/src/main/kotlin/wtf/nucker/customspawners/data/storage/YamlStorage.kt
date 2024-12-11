package wtf.nucker.customspawners.data.storage

import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.data.PlayerData
import java.util.*


class YamlStorage : DataStorage {

	private val loader: YamlConfigurationLoader = ConfigManager.retrieveLoaderYaml("data.yml")
	private val file: CommentedConfigurationNode = loader.load()


	override fun retrieveData(uuid: UUID): PlayerData {
		val section = file.node(uuid.toString())
		if(section.empty()) {
			val data = PlayerData()
			section.set(data)
			loader.save(file)
			return data
		}
		return section.get(PlayerData::class.java)!!
	}

	override fun updateData(uuid: UUID, newData: PlayerData) {
		val section = file.node(uuid.toString())
		section.set(newData)
		loader.save(file)
	}
}