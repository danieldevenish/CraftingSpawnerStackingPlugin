package wtf.nucker.customcrafting.recipe

import org.spongepowered.configurate.ConfigurationNode
import wtf.nucker.core.config.adapter.Adapter
import wtf.nucker.customcrafting.recipe.shape.FluidRecipeShape
import wtf.nucker.customcrafting.recipe.shape.RecipeShape
import wtf.nucker.customcrafting.recipe.shape.RigidRecipeShape
import java.lang.reflect.Type

class RecipeShapeAdapter : Adapter<RecipeShape> {

	override val type: Class<RecipeShape> = RecipeShape::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): RecipeShape? {
		if(node.raw() == null) return null

		return if(node.node("type").string == "rigid") {
			RigidRecipeShape(node.node("items").getList(RecipeShape.CraftingEntry::class.java)!! ?: emptyList())
		} else {
			FluidRecipeShape(node.node("items").getList(RecipeShape.CraftingEntry::class.java)!! ?: emptyList())
		}
	}

	override fun serialize(type: Type, shape: RecipeShape?, node: ConfigurationNode) {
		if(shape == null) {
			node.raw(null)
			return
		}
		if(shape is FluidRecipeShape) {
			node.node("type").set("fluid")
			shape.items.forEachIndexed { i, entry ->
				node.node("items").node(i).set(entry)
			}
		} else if(shape is RigidRecipeShape) {
			node.node("type").set("fluid")
			shape.items.forEachIndexed { i, entry ->
				node.node("items").node(i).set(entry)
			}
		}
	}
}