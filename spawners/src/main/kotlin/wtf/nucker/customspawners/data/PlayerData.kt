package wtf.nucker.customspawners.data

import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class PlayerData(
	val eco: Int = 0,
)
