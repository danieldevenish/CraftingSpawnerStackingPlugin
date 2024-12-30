package wtf.nucker.customspawners.config.adapter

import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.spongepowered.configurate.ConfigurationNode
import java.lang.reflect.Type

class EnchantmentAdapter : Adapter<Enchantment> {
	override val type: Class<Enchantment> = Enchantment::class.java

	override fun deserialize(type: Type, node: ConfigurationNode): Enchantment? {
		if(node.isNull) return null
		val namespace = NamespacedKey.fromString(node.string ?: return null) ?: return null

		val registryAccess = RegistryAccess.registryAccess()
		return registryAccess.getRegistry(RegistryKey.ENCHANTMENT).get(namespace)
	}

	override fun serialize(type: Type, enchant: Enchantment?, node: ConfigurationNode) {
		if(enchant == null) {
			node.raw(null)
			return
		}

		node.set(enchant.key.asString())
	}

}