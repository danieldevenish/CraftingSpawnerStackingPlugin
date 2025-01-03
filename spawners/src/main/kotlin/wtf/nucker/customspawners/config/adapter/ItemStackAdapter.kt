package wtf.nucker.customspawners.config.adapter

import com.willfp.eco.core.items.Items
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.lang.reflect.Type

class ItemStackAdapter : Adapter<ItemStack> {

	override val type: Class<ItemStack> = ItemStack::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): ItemStack? {
		if(node.isNull) return null
		val schema = node.get(ItemStackYamlSchema::class.java)!!
		val item: ItemStack
		if(schema.category == ItemStackYamlSchema.ItemCategory.ECO) {
			item = Items.lookup(schema.type).item
		} else {
			item = ItemStack(Material.valueOf(schema.type))

			schema.meta?.apply {
				item.amount = amount
				item.editMeta {
					it.itemName(name)
					it.lore(lore)
					it.setCustomModelData(modelData)
					enchantments.forEach { (enchant, level) ->
						it.addEnchant(enchant, level, true)
					}
					it.addItemFlags(*flags.toTypedArray())
				}
			}
		}
		return item
	}

	override fun serialize(type: Type, item: ItemStack?, node: ConfigurationNode) {
		if(item == null) {
			node.raw(null)
			return
		}

		try {
			Items.getCustomItem(item)?.apply {
				node.set(ItemStackYamlSchema(
					ItemStackYamlSchema.ItemCategory.ECO,
					key.key,
					null
				))
				return@serialize
			}
		} catch (_: NullPointerException) {} // No ecoitems insta;

		node.set(ItemStackYamlSchema(
			ItemStackYamlSchema.ItemCategory.MINECRAFT,
			item.type.name,
			ItemStackYamlSchema.ItemMetaSchema(
				item.itemMeta?.itemName(),
				item.itemMeta?.lore(),
				item.amount,
				if(item.itemMeta?.hasCustomModelData() == true) item.itemMeta?.customModelData else null,
				item.enchantments,
				item.itemFlags.toList()
			)
		))
	}

	@ConfigSerializable
	private data class ItemStackYamlSchema(
		val category: ItemCategory = ItemCategory.MINECRAFT,
		val type: String = Material.GRASS_BLOCK.name,
		val meta: ItemMetaSchema? = ItemMetaSchema()
		) {

		@ConfigSerializable
		data class ItemMetaSchema(
			val name: Component? = Component.text("Grass Block", NamedTextColor.GREEN),
			val lore: List<Component>? = listOf(Component.text("This is a grass block", NamedTextColor.GRAY)),
			val amount: Int = 1,
			val modelData: Int? = null,
			val enchantments: Map<Enchantment, Int> = emptyMap(),
			val flags: List<ItemFlag> = emptyList(),
		)

		enum class ItemCategory {
			MINECRAFT,
			ECO
		}
	}
}