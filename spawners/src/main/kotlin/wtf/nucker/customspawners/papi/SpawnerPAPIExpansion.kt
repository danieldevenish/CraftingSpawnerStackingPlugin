package wtf.nucker.customspawners.papi

import org.bukkit.plugin.Plugin
import wtf.nucker.core.placeholder.GenericPAPIExpansion
import wtf.nucker.core.placeholder.Placeholder
import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.papi.placeholder.FuelPlaceholder

class SpawnerPAPIExpansion(override val basePlugin: Plugin, storage: DataStorage) : GenericPAPIExpansion() {
	override val subPlaceholders: List<Placeholder> = listOf(
		FuelPlaceholder(storage)
	)
}