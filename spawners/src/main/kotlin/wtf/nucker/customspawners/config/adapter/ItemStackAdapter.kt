package wtf.nucker.customspawners.config.adapter

import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.ConfigurationNode
import java.lang.reflect.Type

@Suppress("UNCHECKED_CAST")
class ItemStackAdapter : Adapter<ItemStack> {

	override val type: Class<ItemStack> = ItemStack::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): ItemStack? {
		if(node.isNull) return null
		val map = node.raw() as? Map<String, Any> ?: return null
		return ItemStack.deserialize(map)
	}

	override fun serialize(type: Type, item: ItemStack?, node: ConfigurationNode) {
		if(item == null) {
			node.raw(null)
			return
		}

		node.set(item.serialize())
	}
}