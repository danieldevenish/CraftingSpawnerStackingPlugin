package wtf.nucker.customspawners.util

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.util.BoundingBox
import kotlin.random.Random


data class CuboidArea(
	private val location1: Location,
	private val location2: Location
) : Area3D {
	private val minX = location1.x.coerceAtMost(location2.x)
	private val maxX = location1.x.coerceAtLeast(location2.x)
	private val minY = location1.y.coerceAtMost(location2.y)
	private val maxY = location1.y.coerceAtLeast(location2.y)
	private val minZ = location1.z.coerceAtMost(location2.z)
	private val maxZ = location1.z.coerceAtLeast(location2.z)


	companion object {
		fun createCuboidFromCenter(center: Location, radiusX: Int, radiusY: Int, radiusZ: Int): CuboidArea {
			val location1 = Location(center.world, center.x - radiusX, center.y - radiusY, center.z - radiusZ)
			val location2 = Location(center.world, center.x + radiusX, center.y + radiusY, center.z + radiusZ)

			return CuboidArea(location1, location2)
		}

		fun createCuboidFromBottomCenter(center: Location, radiusX: Int, radiusY: Int, radiusZ: Int) : CuboidArea {
			val location1 = Location(center.world, center.x - radiusX, center.y, center.z - radiusZ)
			val location2 = Location(center.world, center.x + radiusX, center.y + radiusY, center.z + radiusZ)

			return CuboidArea(location1, location2)
		}
	}

	override val center: Location
		get() {
			val centerX = (location1.x + location2.x) / 2.0
			val centerY = (location1.y + location2.y) / 2.0
			val centerZ = (location1.z + location2.z) / 2.0
			val world = location1.world // Assuming both locations are in the same world
			return Location(world, centerX, centerY, centerZ)
		}

	override fun generateRandomLocation(): Location {
		val randomX = Random.nextDouble(minX, maxX)
		val randomY = Random.nextDouble(minY, maxY)
		val randomZ = Random.nextDouble(minZ, maxZ)

		return Location(location1.world, randomX, randomY, randomZ)
	}

	override operator fun contains(location: Location): Boolean {
		return (location.x in minX..maxX && location.y in minY..maxY && location.z in minZ..maxZ)
	}

	override fun collateBlocks(): List<Block> {
		val blocks = mutableListOf<Block>()

		for (x in minX.toInt()..maxX.toInt()) {
			for (y in minY.toInt()..maxY.toInt()) {
				for (z in minZ.toInt()..maxZ.toInt()) {
					blocks.add(location1.world.getBlockAt(x, y, z))
				}
			}
		}

		return blocks
	}

	override fun toBoundingBox(): BoundingBox {
		return BoundingBox.of(location1, location2)
	}
}
