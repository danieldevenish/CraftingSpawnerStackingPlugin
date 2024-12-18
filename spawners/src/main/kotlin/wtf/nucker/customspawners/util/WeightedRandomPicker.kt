package wtf.nucker.customspawners.util

import kotlin.random.Random

object WeightedRandomPicker {

	fun <T> pickRandom(items: Map<T, Double>): T {
		if (items.isEmpty()) throw IllegalArgumentException("The items map cannot be empty.")

		val cumulativeWeights = mutableListOf<Double>()
		var totalWeight = 0.0

		for (weight in items.values) {
			if (weight <= 0) throw IllegalArgumentException("Weights must be greater than 0.")
			totalWeight += weight
			cumulativeWeights.add(totalWeight)
		}

		val randomValue = Random.nextDouble(totalWeight)

		val index = cumulativeWeights.binarySearch(randomValue).let {
			if (it < 0) -(it + 1) else it
		}

		return items.keys.elementAt(index)
	}
}