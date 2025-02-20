package wtf.nucker.customcrafting.papi

import org.bukkit.plugin.Plugin
import wtf.nucker.core.placeholder.GenericPAPIExpansion
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customcrafting.data.storage.DataStorage
import wtf.nucker.customcrafting.papi.placeholder.CurrentFuelPlaceholder
import wtf.nucker.customcrafting.papi.placeholder.RequiredFuelPlaceholder
import wtf.nucker.customcrafting.papi.placeholder.TimeRemainingPlaceholder

class CraftingPAPIExpansion(override val basePlugin: Plugin, storage: DataStorage) : GenericPAPIExpansion() {
	override val subPlaceholders: List<Placeholder> = listOf(
		CurrentFuelPlaceholder(storage),
		TimeRemainingPlaceholder(storage),
		RequiredFuelPlaceholder(storage),
	)
}