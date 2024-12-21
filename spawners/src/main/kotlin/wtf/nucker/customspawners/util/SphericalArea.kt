package wtf.nucker.customspawners.util

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.util.BoundingBox
import kotlin.math.acos
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class SphericalArea(
	override val center: Location,
	private val radius: Int
) : Area3D {

	override fun generateRandomLocation(): Location {
		val u = Random.nextDouble()
		val v = Random.nextDouble()
		val theta = 2 * Math.PI * u
		val phi = acos(2 * v - 1)
		val r = radius * cbrt(Random.nextDouble())

		val x = r * sin(phi) * cos(theta)
		val y = r * sin(phi) * sin(theta)
		val z = r * cos(phi)

		return Location(center.world, center.x + x, center.y + y, center.z + z)
	}

	override operator fun contains(location: Location): Boolean {
		val distanceSquared = center.distanceSquared(location)
		return distanceSquared <= radius * radius
	}

	override fun collateBlocks(): List<Block> {
		val blocks = mutableListOf<Block>()
		val world = center.world
		val radiusSquared = radius * radius

		for (x in (center.x - radius).toInt()..(center.x + radius).toInt()) {
			for (y in (center.y - radius).toInt()..(center.y + radius).toInt()) {
				for (z in (center.z - radius).toInt()..(center.z + radius).toInt()) {
					val location = Location(world, x.toDouble(), y.toDouble(), z.toDouble())
					if (center.distanceSquared(location) <= radiusSquared) {
						blocks.add(world.getBlockAt(x, y, z))
					}
				}
			}
		}

		return blocks
	}

	override fun toBoundingBox(): BoundingBox {
		return BoundingBox.of(center, radius.toDouble(), radius.toDouble(), radius.toDouble())
	}
}