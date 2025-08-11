package wtf.nucker.core.item

import com.nexomc.nexo.api.NexoItems
import org.bukkit.inventory.ItemStack

class NexoItem(id: String) : GenericItem(id) {
    override fun toItemStack(): List<ItemStack> = listOf(NexoItems.itemFromId(id)?.build()!!)
}