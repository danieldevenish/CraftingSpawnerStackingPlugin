package wtf.nucker.core.item

import org.bukkit.Location
import org.bukkit.inventory.ItemStack

abstract class GenericItem(internal val id: String) {

    abstract fun toItemStack(): List<ItemStack>

    fun dropItem(location: Location) {
        toItemStack().forEach { item ->
            location.world.dropItemNaturally(location, item)
        }
    }}