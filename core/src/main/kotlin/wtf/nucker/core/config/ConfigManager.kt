package wtf.nucker.core.config

import net.kyori.adventure.text.Component
import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.kotlin.extensions.get
import org.spongepowered.configurate.kotlin.objectMapperFactory
import org.spongepowered.configurate.serialize.TypeSerializerCollection
import org.spongepowered.configurate.yaml.NodeStyle
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import wtf.nucker.core.config.adapter.*
import java.nio.file.Path
import kotlin.io.path.absolutePathString

object ConfigManager {
	private val serializers: TypeSerializerCollection = TypeSerializerCollection.builder()
		.registerAdapter(LocationAdapter())
		.registerAdapter(EnchantmentAdapter())
		.registerAdapter(ItemStackAdapter())
		.register(Component::class.java, ComponentSerializer())
		.build()

	inline fun <reified T : Any> loadConfig(
		name: String,
		customPath: Path,
		extraSerializers: TypeSerializerCollection = TypeSerializerCollection.builder().build()
		): T {
		val loader = /* if(name.endsWith(".json")) retrieveLoaderJson(name) else */ retrieveLoaderYaml(name, customPath, extraSerializers)

		val node = loader.load()
		val config = node.get(T::class)!!
		saveConfig(name, config, customPath, extraSerializers)
		return config
	}

	fun <T : Any> saveConfig(
		name: String, configClass: T,
		customPath: Path,
		extraSerializers: TypeSerializerCollection = TypeSerializerCollection.builder().build()
	) {
		val loader = /* if(name.endsWith(".json")) retrieveLoaderJson(name) else */ retrieveLoaderYaml(name, customPath, extraSerializers)

		val node: CommentedConfigurationNode = loader.load()

		node.set(configClass::class.java, configClass)
		loader.save(node)
	}

	fun retrieveLoaderYaml(
		name: String, customPath: Path,
		extraSerializers: TypeSerializerCollection = TypeSerializerCollection.builder().build()
	): YamlConfigurationLoader = YamlConfigurationLoader.builder()
		.path(Path.of(customPath.absolutePathString(), name))
		.defaultOptions {
			it.shouldCopyDefaults(true)
			it.serializers { builder ->
				builder.registerAll(serializers)
				builder.registerAll(extraSerializers)
				builder.registerAnnotatedObjects(objectMapperFactory())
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