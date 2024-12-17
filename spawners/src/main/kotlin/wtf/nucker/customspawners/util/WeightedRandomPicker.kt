package wtf.nucker.customspawners.util

import kotlin.random.Random

object WeightedRandomPicker {

	fun <T> pickRandom(items: Map<T, Double>): T {
		if (items.isEmpty()) throw IllegalArgumentException("The items map cannot be empty.")

		// Step 1: Precompute cumulative weights
		val cumulativeWeights = mutableListOf<Double>()
		var totalWeight = 0.0

		for (weight in items.values) {
			if (weight <= 0) throw IllegalArgumentException("Weights must be greater than 0.")
			totalWeight += weight
			cumulativeWeights.add(totalWeight)
		}

		// Step 2: Generate a random value in range [0.0, totalWeight)
		val randomValue = Random.nextDouble(totalWeight)

		// Step 3: Find the index where cumulativeWeight >= randomValue
		val index = cumulativeWeights.binarySearch(randomValue).let {
			if (it < 0) -(it + 1) else it
		}

		// Step 4: Return the corresponding item
		return items.keys.elementAt(index)
	}
}