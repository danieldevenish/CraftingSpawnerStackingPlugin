package wtf.nucker.core.plugin

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPIBukkitConfig
import dev.jorel.commandapi.arguments.Argument
import org.bukkit.plugin.java.JavaPlugin

class CustomCorePlugin : JavaPlugin() {

	private val reloadFunctions: MutableList<() -> Unit> = mutableListOf()
	private val subCommands: MutableMap<String, Argument<*>.() -> Unit> = mutableMapOf()

	override fun onLoad() {
		CommandAPI.onLoad(
			CommandAPIBukkitConfig(this)
				.silentLogs(true)
				.usePluginNamespace()
		)
	}

	override fun onEnable() {
		CommandAPI.onEnable()
		CoreCommand(reloadFunctions, subCommands)
	}

	fun addReloadFunction(function: () -> Unit) {
		reloadFunctions.add(function)
	}

	fun addSubCommand(name: String, executable: Argument<*>.() -> Unit) {
		subCommands[name] = executable
	}
}