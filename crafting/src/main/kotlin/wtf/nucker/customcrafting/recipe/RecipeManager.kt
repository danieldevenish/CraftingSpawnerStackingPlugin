package wtf.nucker.customcrafting.recipe

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.serialize.TypeSerializerCollection
import wtf.nucker.core.config.ConfigManager
import wtf.nucker.core.config.adapter.registerAdapter
import wtf.nucker.customcrafting.CustomCrafting.Companion.CONFIG_FOLDER
import wtf.nucker.customcrafting.recipe.shape.FluidRecipeShape
import wtf.nucker.customcrafting.recipe.shape.RecipeShape
import java.nio.file.Files
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.io.path.notExists

class RecipeManager {

	companion object {
		private val RECIPE_FOLDER = CONFIG_FOLDER.resolve("recipes")
	}

	private val extraSerializers = TypeSerializerCollection.builder().registerAdapter(RecipeShapeAdapter()).build()

	init {
		if(RECIPE_FOLDER.notExists()) Files.createDirectory(RECIPE_FOLDER)
		if(RECIPE_FOLDER.resolve("example-recipe.yml").notExists()) {
			val recipe = CustomRecipe(
				25,
				15,
				FluidRecipeShape(listOf(RecipeShape.CraftingEntry(ItemStack(Material.DIAMOND)))),
				ItemStack(Material.NETHERITE_INGOT)
			)
			val loader =
				ConfigManager.retrieveLoaderYaml(
					"example-recipe.yml",
					customPath = RECIPE_FOLDER,
					extraSerializers = extraSerializers
				)
			val yaml = loader.load()
			yaml.set(recipe)
			loader.save(yaml)
		}
	}

	private val registeredRecipes: List<CustomRecipe> = Files.list(RECIPE_FOLDER)
		.toList()
		.filter { it.isRegularFile() }
		.filter { it.name.endsWith(".yml") }
		.map {
			ConfigManager.loadConfig<CustomRecipe>(it.name, RECIPE_FOLDER, extraSerializers)
		}

	fun processCraft(input: List<ItemStack>): CustomRecipe? = registeredRecipes.firstOrNull { it.shape.calculateCraft(input) }
}