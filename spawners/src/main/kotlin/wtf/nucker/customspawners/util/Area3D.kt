package wtf.nucker.customspawners.util

import org.bukkit.Location

interface Area3D {

	val center: Location

	fun generateRandomLocation(): Location

	operator fun contains(location: Location): Boolean
}