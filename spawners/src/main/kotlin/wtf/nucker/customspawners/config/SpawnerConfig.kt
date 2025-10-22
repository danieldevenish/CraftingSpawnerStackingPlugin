package wtf.nucker.customspawners.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.entity.EntityType
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment
import java.util.*

@ConfigSerializable
data class SpawnerConfig(
	val spawnArea: SpawnAreaConfig = SpawnAreaConfig(),
	val spawnRate: Long = 15,
	val spawnQuantity: Int = 1,
	val maxMobs: Int = 10,
	val stackable: Boolean = true,
	val maxStack: Int = 128,
	val spawns: List<SpawnConfig> = listOf(SpawnConfig(id = EntityType.COW.name), SpawnConfig(type = SpawnEntityType.ITEM, id = Material.DIAMOND.name, group = "group1")),
	val groupChances: Map<String, Double> = mapOf("group1" to 0.5),
	@Comment("Leave lists empty for no condition checks")
	val conditions: SpawnConditions = SpawnConditions(),
	val hologramText: List<Component> = listOf(Component.text("Spawner Name", NamedTextColor.RED)),
	val itemName: Component = Component.text("Spawner Name", NamedTextColor.RED),
	val itemLore: List<Component> = listOf(Component.text("Spawns mob every 15 seconds", NamedTextColor.LIGHT_PURPLE)),
	val menuTitle: Component = Component.text("Spawner Name", NamedTextColor.RED),
	val headItem: ItemStack = ItemStack(Material.CREEPER_HEAD),
	val quantityItem: ItemStack = ItemStack(Material.PAPER).apply {
		editMeta {
			it.itemName(Component.text("Spawn Quantity:", NamedTextColor.LIGHT_PURPLE))
			it.lore(listOf(
				Component.text("%spawn_quantity%", NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false)
			))
		}
	},
	val infusionSettings: Optional<InfusionSettings> = Optional.empty(),
) {
	@ConfigSerializable
	data class SpawnAreaConfig(
		val type: SpawnAreaType = SpawnAreaType.SQUARE,
		val blocksAbove: Int = 10,
		val blocksAround: Int = 10,
	)

	@ConfigSerializable
	data class SpawnConfig(
		val type: SpawnEntityType = SpawnEntityType.MOB,
		val id: String = EntityType.CREEPER.name,
		val chance: Double = 1.0,
		val group: String = ""
	)

	@ConfigSerializable
	data class SpawnConditions(
		val mustIncludeBlocks: List<Material> = emptyList(),
		val mustExcludeBlocks: List<Material> = emptyList(),
		val yRanges: List<String> = listOf("0<y<100"),
		val biomeType: List<String> = emptyList(), // TODO: Use biome enum,
		val worlds: List<String> = emptyList(),
	)

	@ConfigSerializable
	data class InfusionSettings(
		val item: ItemStack = ItemStack(Material.GOLD_INGOT)
			.also { it.editMeta { meta -> meta.itemName(Component.text("Uninfused Spawner", NamedTextColor.LIGHT_PURPLE)) } },
		val cost: Int = 20,
	)

	enum class SpawnAreaType {
		SQUARE,
		CIRCLE
	}

	enum class SpawnEntityType {
		ITEM,
		MOB,
		MYTHIC_MOB,
		ECO_ITEM,
		ECO_ARMOR,
		ECO_MOBS,
		NEXO_ITEM
	}
}