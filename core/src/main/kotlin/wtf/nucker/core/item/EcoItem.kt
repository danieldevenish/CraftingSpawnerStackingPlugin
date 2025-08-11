package wtf.nucker.core.item

import com.willfp.eco.core.items.Items
import org.bukkit.inventory.ItemStack

class EcoItem(id: String) : GenericItem(id) {
    override fun toItemStack(): List<ItemStack> = listOf(Items.lookup(id).item)
}