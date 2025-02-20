package wtf.nucker.customcrafting.data

import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class PlayerData(
	var fuel: Int = 0,
	var timeRemaining: Int? = null,
	var currentRequiredFuel: Int? = null
)
