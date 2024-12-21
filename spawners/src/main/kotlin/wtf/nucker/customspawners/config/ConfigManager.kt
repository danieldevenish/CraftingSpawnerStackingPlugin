package wtf.nucker.customspawners.config

import org.bukkit.Bukkit
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.serialize.TypeSerializerCollection
import org.spongepowered.configurate.yaml.NodeStyle
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.customspawners.config.adapter.ComponentAdapter
import wtf.nucker.customspawners.config.adapter.ItemStackAdapter
import wtf.nucker.customspawners.config.adapter.LocationAdapter
import wtf.nucker.customspawners.config.adapter.register
import java.nio.file.Path

object ConfigManager {
	private const val FOLDER_NAME = "CustomSpawners"

	private val serializers: TypeSerializerCollection = TypeSerializerCollection.builder()
		.register(ComponentAdapter())
		.register(LocationAdapter())
		.register(ItemStackAdapter())
		.build()

	inline fun <reified T : Any> loadConfig(name: String): T {
		val loader = /* if(name.endsWith(".json")) retrieveLoaderJson(name) else */ retrieveLoaderYaml(name)

		val node = loader.load()
		val config = node.get(T::class.java)!!
		reloadConfig(name, config)
		return config
	}

	fun <T : Any> reloadConfig(name: String, configClass: T) {
		val loader = /* if(name.endsWith(".json")) retrieveLoaderJson(name) else */ retrieveLoaderYaml(name)

		val node: ConfigurationNode = loader.load()

		node.set(configClass::class.java, configClass)
		loader.save(node)
	}

	fun retrieveLoaderYaml(name: String): YamlConfigurationLoader = YamlConfigurationLoader.builder()
		.path(Path.of(Bukkit.getPluginsFolder().absolutePath, FOLDER_NAME, name))
		.defaultOptions {
			it.shouldCopyDefaults(true)
			it.serializers { builder ->
				builder.registerAll(serializers)
			}
		}
		.indent(4)
		.nodeStyle(NodeStyle.BLOCK)
		.build()

//	fun retrieveLoaderJson(name: String): GsonConfigurationLoader = GsonConfigurationLoader.builder()
//		.path(Path.of(Bukkit.getPluginsFolder().absolutePath, FOLDER_NAME, name))
//		.defaultOptions {
//			it.shouldCopyDefaults(true)
//			it.serializers { builder ->
//				builder.registerAll(serializers)
//			}
//		}
//		.indent(4)
//		.build()
}