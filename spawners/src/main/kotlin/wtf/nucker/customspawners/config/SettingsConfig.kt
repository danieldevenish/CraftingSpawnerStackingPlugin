package wtf.nucker.customspawners.config

import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

@ConfigSerializable
data class SettingsConfig(
	val storage: StorageSettings = StorageSettings(),
	val taskFrequency: Long = 1L,
) {
	@ConfigSerializable
	data class StorageSettings(
		val type: String = "yaml",
		@Comment("Leave blank for non database types")
		val connectionUri: String = "",
		val username: String = "",
		val password: String = "",
	)
}