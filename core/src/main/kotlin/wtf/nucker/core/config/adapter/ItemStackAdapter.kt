package wtf.nucker.core.config.adapter

import com.nexomc.nexo.api.NexoItems
import com.willfp.eco.core.items.Items
import com.willfp.ecoarmor.sets.ArmorSets
import com.willfp.ecoarmor.sets.ArmorSlot
import dev.lone.itemsadder.api.CustomStack
import me.arcaniax.hdb.api.HeadDatabaseAPI
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.kotlin.extensions.get
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.lang.reflect.Type

class ItemStackAdapter : Adapter<ItemStack> {

	override val type: Class<ItemStack> = ItemStack::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): ItemStack? {
		if(node.isNull) return null
		val schema = node.get(ItemStackYamlSchema::class)!!
		val item: ItemStack = when (schema.type) {
			ItemStackYamlSchema.ItemType.ECO_ITEM -> Items.lookup(schema.id).item
			ItemStackYamlSchema.ItemType.ECO_ARMOR -> ArmorSets.getByID(schema.id)!!.getItemStack(ArmorSlot.getSlot(schema.armorSlot!!)!!)
			ItemStackYamlSchema.ItemType.ITEM_ADDER -> CustomStack.getInstance(schema.id)!!.itemStack
			ItemStackYamlSchema.ItemType.NEXO -> NexoItems.itemFromId(schema.id)?.build()!!
            ItemStackYamlSchema.ItemType.HEADS_DB -> HeadDatabaseAPI().getItemHead(schema.id)!!
			ItemStackYamlSchema.ItemType.MINECRAFT -> ItemStack(Material.valueOf(schema.id)).also { item ->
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
					ItemStackYamlSchema.ItemType.ECO_ITEM,
					key.key,
					null
				))
				return@serialize
			}
			// TODO: eco armor
			CustomStack.byItemStack(item)?.apply {
				node.set(ItemStackYamlSchema(
					ItemStackYamlSchema.ItemType.ECO_ITEM,
					id,
					null
				))
				return@serialize
			}
			NexoItems.idFromItem(item)?.apply {
				node.set(ItemStackYamlSchema(
					ItemStackYamlSchema.ItemType.ECO_ITEM,
					this,
					null
				))
			}
            HeadDatabaseAPI().getItemID(item)?.apply {
                node.set(ItemStackYamlSchema(
                    ItemStackYamlSchema.ItemType.HEADS_DB,
                    this,
                    null
                ))
            }
		} catch (_: NoClassDefFoundError) {} // No ecoitems insta;

		node.set(ItemStackYamlSchema(
			ItemStackYamlSchema.ItemType.MINECRAFT,
			item.type.name,
			null,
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
	data class ItemStackYamlSchema(
		val type: ItemType = ItemType.MINECRAFT,
		val id: String = Material.GRASS_BLOCK.name,
		val armorSlot: String? = null,
		val meta: ItemMetaSchema? = ItemMetaSchema()
		) {

		@ConfigSerializable
		data class ItemMetaSchema(
			val name: Component? = null,
			val lore: List<Component>? = null,
			val amount: Int = 1,
			val modelData: Int? = null,
			val enchantments: Map<Enchantment, Int> = emptyMap(),
			val flags: List<ItemFlag> = emptyList(),
		)

		enum class ItemType {
			MINECRAFT,
			ECO_ITEM,
			ECO_ARMOR,
			ITEM_ADDER,
			NEXO,
            HEADS_DB
		}
	}
}