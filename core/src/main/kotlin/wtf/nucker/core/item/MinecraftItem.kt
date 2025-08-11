package wtf.nucker.core.item

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

class MinecraftItem(id: String) : GenericItem(id) {

    override fun toItemStack(): List<ItemStack> = listOf(ItemStack(Material.valueOf(id)))
}