package wtf.nucker.customspawners.booster

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.CommentedConfigurationNode
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.customspawners.CustomSpawners.Companion.CONFIG_FOLDER

class BoosterManager {

	private val boosterConfigLoader = ConfigManager.retrieveLoaderYaml("boosters.yml", CONFIG_FOLDER)
	private var boosterConfig: CommentedConfigurationNode = boosterConfigLoader.load()

	init {
		if(boosterConfig.childrenList().isEmpty()) { // Default config
			boosterConfig.node("example").set(Booster(
				"example",
				ItemStack(Material.DIAMOND).apply { editMeta { it.displayName(Component.text("Example Booster", NamedTextColor.YELLOW)) } },
				1.25,
				0.0,
				60,
				emptyList(),
				listOf("vanilla-creeper")
			))
			boosterConfigLoader.save(boosterConfig)
		}
	}

	fun getBooster(id: String): Booster? {
		return boosterConfig.node(id).get(Booster::class.java)
	}

	fun reloadConfig() {
		boosterConfig = boosterConfigLoader.load()
	}
}