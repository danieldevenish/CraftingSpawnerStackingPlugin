package wtf.nucker.customcrafting.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class MessagesConfig(
	val pluginReloaded: Component = Component.text("Plugin Reloaded", NamedTextColor.GREEN),
	val moreFuelRequired: Component = Component.text("You need more fuel", NamedTextColor.RED),
	val itemsRequired: Component = Component.text("You are missing some items", NamedTextColor.RED),
	val viewFuel: Component = Component.text("Fuel: %fuel%", NamedTextColor.WHITE),
	val updatedFuel: Component = Component.text("Fuel updated", NamedTextColor.GREEN),
)
