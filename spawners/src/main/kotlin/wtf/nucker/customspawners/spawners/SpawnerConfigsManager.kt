package wtf.nucker.customspawners.spawners

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.entity.EntityType
import wtf.nucker.customspawners.config.ConfigManager
import wtf.nucker.customspawners.config.SpawnerConfig
import java.nio.file.Files
import java.nio.file.Path
import java.util.*
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.notExists

class SpawnerConfigsManager {

	companion object {
		private val PLUGIN_FOLDER = Path.of(Bukkit.getPluginsFolder().absolutePath, ConfigManager.FOLDER_NAME)
		private val SPAWNER_FOLDER = PLUGIN_FOLDER.resolve("spawners")
	}

	init {
		if(SPAWNER_FOLDER.notExists()) Files.createDirectory(SPAWNER_FOLDER)
		EntityType
			.entries
			.filter { it.isAlive }
			.filter { SPAWNER_FOLDER.resolve("vanilla-${it.name.lowercase()}.yml").notExists() }
			.forEach {
				val spawns: MutableList<SpawnerConfig.SpawnConfig> = mutableListOf(
					SpawnerConfig.SpawnConfig(
						id = it.name,
						chance = 0.25
					)
				)
				for (i in 2..4) {
					repeat(i) { _ ->
						spawns.add(SpawnerConfig.SpawnConfig(
							id = it.name,
							group = "in$i"
						))
					}
				}
				val config = SpawnerConfig(
					SpawnerConfig.SpawnAreaConfig(blocksAbove = 3, blocksAround = 9),
					maxMobs = 0,
					stackable = false,
					spawns = spawns,
					groupChances = listOf("in2", "in3", "in4").associateWith { 0.25 },
					conditions = SpawnerConfig.SpawnConditions(yRanges = emptyList()),
					hologramText = listOf(Component.text("${it.name} spawner", NamedTextColor.LIGHT_PURPLE)),
					infusionSettings = Optional.empty()
				)
				val loader =
					ConfigManager.retrieveLoaderYaml("vanilla-${it.name.lowercase()}.yml", customPath = SPAWNER_FOLDER)
				val yaml = loader.load()
				yaml.set(config)
				loader.save(yaml)
			}
	}

	fun loadConfigs(): Map<String, SpawnerConfig> {
		return Files.list(SPAWNER_FOLDER)
			.toList()
			.filter { it.isRegularFile() }
			.filter { it.name.endsWith(".yml") }
			.associate {
				it.name.replace(".yml", "") to ConfigManager.loadConfig<SpawnerConfig>(it.name, SPAWNER_FOLDER)
			}

	}
}