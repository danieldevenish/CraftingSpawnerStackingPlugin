package wtf.nucker.customspawners.data.storage

import org.bukkit.Bukkit
import org.bukkit.Location
import wtf.nucker.customspawners.config.SettingsConfig
import wtf.nucker.customspawners.data.PlayerData
import wtf.nucker.customspawners.data.SpawnerData
import java.sql.DriverManager
import java.util.*

class SqlDataStorage(storageSettings: SettingsConfig.StorageSettings) : DataStorage {

	private val connection = DriverManager.getConnection(storageSettings.connectionUri, storageSettings.username, storageSettings.password)

	init {
		val statement = connection.createStatement()
		statement.executeUpdate("""
			CREATE DATABASE IF NOT EXISTS custom_spawners;
		""".trimIndent())
		statement.executeUpdate("USE custom_spawners")
		statement.executeUpdate("""
			CREATE TABLE IF NOT EXISTS PlayerData(
				uuid Char(36) NOT NULL PRIMARY KEY,
				fuel INT NOT NULL
			);
		""".trimIndent())
		statement.executeUpdate("""
			CREATE TABLE IF NOT EXISTS SpawnerData(
				world VARCHAR(255) NOT NULL,
			    x DOUBLE NOT NULL,
			    y DOUBLE NOT NULL,
			    z DOUBLE NOT NULL,
			    `type` VARCHAR(255) NOT NULL,
				placedBy Char(36) NOT NULL,
			    stacking INT NOT NULL,
			    enableHologram BOOLEAN NOT NULL,
			    PRIMARY KEY (world, x, y, z)
			);
		""".trimIndent())
		statement.close()
		Bukkit.getLogger().info("Successfully connected to Database")
	}

	override fun retrievePlayerData(uuid: UUID): PlayerData {
		val statement = connection.createStatement()
		val results = statement.executeQuery("""
			SELECT * FROM PlayerData
			WHERE uuid = '$uuid';
		""".trimIndent())
		val data: PlayerData = if(results.next()) {
			PlayerData(results.getInt("fuel"))
		} else {
			val newData = PlayerData()
			statement.executeUpdate("""
				INSERT INTO PlayerData(uuid, fuel)
				VALUES ('$uuid', ${newData.fuel});
			""".trimIndent())
			newData
		}

		statement.close()
		return data
	}

	override fun updatePlayerData(uuid: UUID, newData: PlayerData) {
		val statement = connection.createStatement()
		statement.executeUpdate("""
			UPDATE PlayerData
			SET fuel = ${newData.fuel}
			WHERE uuid = '$uuid';
		""".trimIndent())
		statement.close()
	}

	override fun addSpawnerData(data: SpawnerData) {
		val statement = connection.createStatement()
		data.apply {
			statement.executeUpdate("""
				INSERT INTO SpawnerData(world, x, y, z, `type`, placedBy, stacking, enableHologram)
				VALUES ('${location.world.name}', ${location.x}, ${location.y}, ${location.z}, '$type', '$placedBy', $stacking, $enableHologram);
			""".trimIndent())
		}
		statement.close()
	}

	override fun removeSpawnerData(location: Location) {
		val statement = connection.createStatement()
		statement.executeUpdate("""
			DELETE FROM SpawnerData
			WHERE world='${location.world.name}' AND x=${location.x} AND y=${location.y} AND z=${location.z}
		""".trimIndent())
	}

	override fun getSpawnerData(): List<SpawnerData> {
		val statement = connection.createStatement()
		val results = statement.executeQuery("""
			SELECT * FROM SpawnerData
		""".trimIndent())

		val spawnerDataList = mutableListOf<SpawnerData>()
		while (results.next()) {
			val location = Location(
				Bukkit.getWorld(results.getString("world")),
				results.getDouble("x"),
				results.getDouble("y"),
				results.getDouble("z")
			)
			val spawnerData = SpawnerData(
				location,
				results.getString("type"),
				UUID.fromString(results.getString("placedBy")),
				results.getInt("stacking"),
				results.getBoolean("enableHologram")
			)
			spawnerDataList.add(spawnerData)
		}
		statement.close()
		return spawnerDataList
	}
}