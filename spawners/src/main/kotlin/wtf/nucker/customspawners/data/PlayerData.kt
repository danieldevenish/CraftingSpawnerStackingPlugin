package wtf.nucker.customspawners.data

import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class PlayerData(
	var eco: Int = 0,
)
