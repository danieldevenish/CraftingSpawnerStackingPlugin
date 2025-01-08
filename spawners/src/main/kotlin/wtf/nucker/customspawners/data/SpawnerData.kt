package wtf.nucker.customspawners.data

import org.bukkit.Bukkit
import org.bukkit.Location
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class SpawnerData(
	val location: Location = Location(Bukkit.getWorlds().first(), 0.0, 0.0, 0.0),
	val type: String = "",
	val stacking: Int = 1,
	var enableHologram: Boolean = true
)