package wtf.nucker.customcrafting.data.storage

import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.customcrafting.CustomCrafting.Companion.CONFIG_FOLDER
import wtf.nucker.customcrafting.data.PlayerData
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
}