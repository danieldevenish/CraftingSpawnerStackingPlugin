package wtf.nucker.customspawners.util

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.util.BoundingBox

interface Area3D {

	val center: Location

	fun generateRandomLocation(): Location

	operator fun contains(location: Location): Boolean

	fun collateBlocks(): List<Block>

	fun toBoundingBox(): BoundingBox
}