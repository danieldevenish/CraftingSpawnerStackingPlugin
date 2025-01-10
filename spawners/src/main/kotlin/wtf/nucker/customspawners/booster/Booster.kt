package wtf.nucker.customspawners.booster

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment
import org.spongepowered.configurate.objectmapping.meta.NodeKey

@ConfigSerializable
data class Booster(
	@NodeKey
	val id: String = "",
	val itemStack: ItemStack = ItemStack(Material.DIAMOND),
	@Comment("100% = 1.0, 50% = 0.5, 25% = 0.25, 250% = 2.5, etc.")
	val ratePercentage: Double = 0.0,
	val amountPercentage: Double = 0.0,
	val duration: Int = 100,
	val includeSpawners: List<String> = emptyList(),
	val excludeSpawners: List<String> = emptyList(),
) {

	companion object {
		val BOOSTER_NAMESPACE = NamespacedKey("customspawners", "booster")
	}

	fun generateItem(): ItemStack {
		return itemStack.apply {
			editMeta { it.persistentDataContainer.set(BOOSTER_NAMESPACE, PersistentDataType.STRING, id) }
		}
	}
}