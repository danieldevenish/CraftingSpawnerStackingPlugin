package wtf.nucker.customspawners.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.entity.EntityType
import org.bukkit.inventory.ItemStack
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

@ConfigSerializable
data class SpawnerConfig(
	val spawnLocations: SpawnLocation = SpawnLocation(),
	val spawnRate: Long = 30 * 5,
	val spawnQuantity: Int = 1,
	val maxMobs: Int = 20,
	val stackable: Boolean = true,
	val mobs: List<MobsConfig> = emptyList(),
	val items: List<ItemsConfig> = emptyList(),
	val groupChances: Map<String, Double> = mapOf("group1" to 0.5),
	@Comment("Leave lists empty for no condition checks")
	val conditions: SpawnConditions = SpawnConditions(),
	val hologramText: List<Component> = listOf(Component.text("Spawner Name", NamedTextColor.RED)),
	val paperItem: ItemStack = ItemStack(Material.PAPER),
	val headItem: ItemStack = ItemStack(Material.CREEPER_HEAD)
) {
	@ConfigSerializable
	data class SpawnLocation(
		val type: String = "square", // TODO: Use enum
		val blocksAbove: Int = 10,
		val blocksAround: Int = 10,
	)

	@ConfigSerializable
	data class MobsConfig(
		val mob: EntityType = EntityType.ZOMBIE,
		@Comment("Set chance to 1 for guarantee that mob will spawn")
		val chance: Double = 1.0,
		val group: String = "group1"
	)
	@ConfigSerializable
	data class ItemsConfig(
		val mob: EntityType = EntityType.ZOMBIE,
		@Comment("Set chance to 1 for guarantee that mob will spawn")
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
}