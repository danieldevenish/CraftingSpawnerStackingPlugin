package wtf.nucker.customcrafting.recipe

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import wtf.nucker.core.config.ConfigManager
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

class RecipeManager {

	companion object {
		private val PLUGIN_FOLDER = Path.of(Bukkit.getPluginsFolder().absolutePath, ConfigManager.FOLDER_NAME)
		private val RECIPE_FOLDER = PLUGIN_FOLDER.resolve("recipes")
	}

	private val registeredRecipes: List<CustomRecipe> = Files.list(RECIPE_FOLDER)
		.toList()
		.filter { it.isRegularFile() }
		.filter { it.name.endsWith(".yml") }
		.map {
			ConfigManager.loadConfig<CustomRecipe>(it.name, RECIPE_FOLDER)
		}

	fun processCraft(input: List<ItemStack>): CustomRecipe? = registeredRecipes.firstOrNull { it.shape.calculateCraft(input) }
}