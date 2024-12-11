package wtf.nucker.customspawners.data

import wtf.nucker.customspawners.data.storage.DataStorage
import wtf.nucker.customspawners.data.storage.YamlStorage

class DataManager {

	val storage: DataStorage;

	init {
		when(val storageType = "") {
			"yml" -> storage = YamlStorage()
			else -> throw IllegalArgumentException("Unable to find data storage type $storageType")
		}
	}
}