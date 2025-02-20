package wtf.nucker.customcrafting.papi

import org.bukkit.plugin.Plugin
import wtf.nucker.core.placeholder.GenericPAPIExpansion
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.papi.placeholder.CurrentFuelPlaceholder

class CraftingPAPIExpansion(override val basePlugin: Plugin, storage: DataStorage) : GenericPAPIExpansion() {
	override val subPlaceholders: List<Placeholder> = listOf(
		CurrentFuelPlaceholder(storage),
	)
}