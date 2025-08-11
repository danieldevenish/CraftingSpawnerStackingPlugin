package wtf.nucker.core.item

import com.willfp.ecoarmor.sets.ArmorSets
import com.willfp.ecoarmor.sets.ArmorSlot
import org.bukkit.inventory.ItemStack

class EcoArmorItem(id: String) : GenericItem(id) {
    override fun toItemStack(): List<ItemStack> = ArmorSlot.entries.map {
        ArmorSets.getByID(id)!!.getItemStack(it)
    }
}