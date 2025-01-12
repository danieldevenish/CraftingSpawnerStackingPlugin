package wtf.nucker.customspawners.config

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class MessagesConfig(
	val pluginReloaded: Component = Component.text("Plugin Reloaded", NamedTextColor.GREEN),
	val unableToFindSpawner: Component = Component.text("Unable to find spawner", NamedTextColor.RED),
	val spawnerAdded: Component = Component.text("Spawner has been added", NamedTextColor.GREEN),
	val unableToFindBooster: Component = Component.text("Unable to find booster", NamedTextColor.RED),
	val unableToLocateSpawner: Component = Component.text("Unable to locate spawner", NamedTextColor.RED),
	val viewFuel: Component = Component.text("Fuel: %fuel%", NamedTextColor.WHITE),
	val updatedFuel: Component = Component.text("Fuel updated", NamedTextColor.GREEN),
	val spawnerGiven: Component = Component.text("Spawner has been given", NamedTextColor.GREEN),
	val noItemToInfuse: Component = Component.text("No item to infuse", NamedTextColor.RED),
	val notUninfusedItem: Component = Component.text("Not an uninfused item", NamedTextColor.RED),
	val missingFuel: Component = Component.text("Not enough fuel", NamedTextColor.RED),
	val successfullyInfused: Component = Component.text("Infused for %cost% fuel", NamedTextColor.GREEN),
	val boosterAlreadyActive: Component = Component.text("Booster already active", NamedTextColor.RED),
	val boosterApplied: Component = Component.text("Booster applied", NamedTextColor.GREEN),
	val hologramEnabled: Component = Component.text("Hologram enabled", NamedTextColor.GREEN),
	val hologramDisabled: Component = Component.text("Hologram disabled", NamedTextColor.RED),
	val spawnerStacked: Component = Component.text("Successfully stacked spawner", NamedTextColor.GREEN),
	val spawnerFailedStack: Component = Component.text("Spawner reached stacking limit", NamedTextColor.GREEN),
)
